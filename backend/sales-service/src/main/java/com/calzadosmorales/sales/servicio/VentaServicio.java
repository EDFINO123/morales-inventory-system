package com.calzadosmorales.sales.servicio;

import com.calzadosmorales.sales.excepcion.ClienteInactivoException;
import com.calzadosmorales.sales.excepcion.RecursoNoEncontradoException;
import com.calzadosmorales.sales.evento.NotificacionVentaEvento;
import com.calzadosmorales.sales.integracion.CatalogoFeignClient;
import com.calzadosmorales.sales.integracion.UsuarioFeignClient;
import com.calzadosmorales.sales.integracion.dto.UsuarioResumen;
import com.calzadosmorales.sales.integracion.dto.VarianteResumen;
import com.calzadosmorales.sales.modelo.Cliente;
import com.calzadosmorales.sales.modelo.DetalleVenta;
import com.calzadosmorales.sales.modelo.PersonaJuridica;
import com.calzadosmorales.sales.modelo.PersonaNatural;
import com.calzadosmorales.sales.modelo.Venta;
import com.calzadosmorales.sales.rabbit.VentaMensajeProductor;
import com.calzadosmorales.sales.repositorio.IClienteRepositorio;
import com.calzadosmorales.sales.repositorio.IVentaRepositorio;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class VentaServicio {

    @Autowired
    private IVentaRepositorio ventaRepository;

    @Autowired
    private IClienteRepositorio clienteRepository;

    // Integracion (Fase 2): la validacion del vendedor se resuelve en auth-service
    // y la validacion/descuento de stock en catalog-service (ambos via Feign).
    @Autowired
    private UsuarioFeignClient usuarioFeignClient;

    @Autowired
    private CatalogoFeignClient catalogoFeignClient;

    @Autowired
    private VentaMensajeProductor ventaMensajeProductor;

    @Transactional(rollbackFor = Exception.class)
    public Venta registrarVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }
        if (venta.getCliente() == null || venta.getCliente().getId_cliente() == null) {
            throw new IllegalArgumentException("id_cliente es requerido");
        }
        if (venta.getIdUsuario() == null) {
            throw new IllegalArgumentException("id_usuario es requerido");
        }

        List<DetalleVenta> detalles = venta.getDetalles();
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un detalle");
        }

        Cliente cliente = clienteRepository.findById(venta.getCliente().getId_cliente())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
        if (!esClienteActivo(cliente)) {
            throw new ClienteInactivoException("No se puede registrar la venta porque el cliente se encuentra inactivo.");
        }

        // Valida el usuario contra auth-service y completa el nombre del vendedor.
        UsuarioResumen usuario = buscarUsuario(venta.getIdUsuario());
        if (usuario == null || !Boolean.TRUE.equals(usuario.getEstado())) {
            throw new IllegalArgumentException("El usuario registrador no existe o se encuentra inactivo");
        }
        venta.setNombreVendedor(usuario.getNombre());

        venta.setCliente(cliente);
        venta.setFecha(LocalDateTime.now());
        venta.setEstado("REGISTRADA");

        String tipoComp = venta.getTipoComprobante() != null ? venta.getTipoComprobante() : "Boleta";
        venta.setTipoComprobante(tipoComp);
        String serie = "Factura".equalsIgnoreCase(tipoComp) ? "F001" : "B001";
        venta.setSerie(serie);

        Integer ultimoCorrelativo = ventaRepository.findMaxCorrelativoBySerie(serie);
        int siguienteCorrelativo = (ultimoCorrelativo != null) ? ultimoCorrelativo + 1 : 1;
        venta.setNumero(String.format("%06d", siguienteCorrelativo));

        List<DetalleVenta> descuentosAplicados = new ArrayList<>();
        try {
            BigDecimal totalVenta = BigDecimal.ZERO;
            for (DetalleVenta detalle : detalles) {
                if (detalle.getIdProducto() == null) {
                    throw new IllegalArgumentException("Cada detalle debe indicar id_producto");
                }
                if (detalle.getIdTalla() == null) {
                    throw new IllegalArgumentException("Cada detalle debe indicar id_talla");
                }

                Integer cantidad = detalle.getCantidad();
                if (cantidad == null || cantidad <= 0) {
                    throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
                }

                VarianteResumen variante = consultarVariante(detalle.getIdProducto(), detalle.getIdTalla());
                if (detalle.getPrecio() == null) {
                    detalle.setPrecio(variante.getPrecio() != null ? variante.getPrecio() : BigDecimal.ZERO);
                }
                Integer stockActual = variante.getStock();
                if (stockActual == null || stockActual < cantidad) {
                    throw new IllegalArgumentException("Stock insuficiente para el producto " + variante.getNombre());
                }

                descontarStock(detalle.getIdProducto(), detalle.getIdTalla(), cantidad);
                descuentosAplicados.add(detalle);

                detalle.setNombreProducto(variante.getNombre());
                detalle.setTalla(variante.getTalla());
                detalle.setSubtotal(detalle.getPrecio().multiply(new BigDecimal(cantidad)));
                totalVenta = totalVenta.add(detalle.getSubtotal());
                detalle.setVenta(venta);
            }
            venta.setTotal(totalVenta);

            Venta ventaGuardada = ventaRepository.save(venta);

            // Se publica el evento SOLO despues de que la transaccion confirme la venta.
            // Si la venta falla, no se alcanza este punto ni se publica nada.
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    ventaMensajeProductor.publicarVentaRegistrada(
                            construirEvento(ventaGuardada, cliente, venta.getNombreVendedor()));
                }
            });

            return ventaGuardada;
        } catch (RuntimeException ex) {
            // Compensacion: si algo fallo despues de descontar stock, se repone
            // lo ya descontado en catalog-service (la transaccion local de venta
            // no puede abarcar servicios externos).
            for (DetalleVenta aplicado : descuentosAplicados) {
                try {
                    reponerStock(aplicado.getIdProducto(), aplicado.getIdTalla(), aplicado.getCantidad());
                } catch (RuntimeException ignorada) {
                    // el fallo original tiene prioridad
                }
            }
            throw ex;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Venta anularVenta(Integer idVenta, Integer idUsuarioActor, String rol) {
        if (idVenta == null) {
            throw new IllegalArgumentException("El id de la venta es requerido");
        }

        Venta venta = ventaRepository.findById(idVenta)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta no encontrada"));

        // Autorizacion: el rol y el id provienen del JWT validado (ActorSeguridad),
        // nunca de datos enviados libremente por el cliente.
        boolean esAdmin = rol != null && "Administrador".equalsIgnoreCase(rol.trim());
        boolean esVendedor = rol != null && "Vendedor".equalsIgnoreCase(rol.trim());
        if (esAdmin) {
            // El administrador puede anular cualquier comprobante.
        } else if (esVendedor) {
            if (!Objects.equals(venta.getIdUsuario(), idUsuarioActor)) {
                throw new SecurityException("Un vendedor solo puede anular sus propias ventas");
            }
        } else {
            throw new SecurityException("Rol no autorizado para anular comprobantes");
        }

        if (!"REGISTRADA".equalsIgnoreCase(venta.getEstado())) {
            throw new IllegalStateException("Solo se pueden anular comprobantes en estado REGISTRADA");
        }

        List<DetalleVenta> detalles = venta.getDetalles();
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalStateException("El comprobante no tiene detalles para reponer el stock");
        }

        List<DetalleVenta> reposicionesAplicadas = new ArrayList<>();
        try {
            for (DetalleVenta detalle : detalles) {
                if (detalle.getIdProducto() == null || detalle.getIdTalla() == null) {
                    throw new IllegalStateException("Detalle incompleto: falta producto o talla");
                }
                Integer cantidad = detalle.getCantidad();
                if (cantidad == null || cantidad <= 0) {
                    throw new IllegalStateException("Cantidad invalida en el detalle del comprobante");
                }

                reponerStock(detalle.getIdProducto(), detalle.getIdTalla(), cantidad);
                reposicionesAplicadas.add(detalle);
            }

            venta.setEstado("ANULADA");
            return ventaRepository.save(venta);
        } catch (RuntimeException ex) {
            // Compensacion: si una reposicion falla a mitad, se vuelve a descontar
            // el stock de las reposiciones ya aplicadas. La venta NO queda anulada
            // porque la transaccion local hace rollback del cambio de estado.
            for (DetalleVenta aplicado : reposicionesAplicadas) {
                try {
                    catalogoFeignClient.descontarStock(Map.of(
                            "id_producto", aplicado.getIdProducto(),
                            "id_talla", aplicado.getIdTalla(),
                            "cantidad", aplicado.getCantidad()));
                } catch (RuntimeException ignorada) {
                    // el fallo original tiene prioridad
                }
            }
            throw ex;
        }
    }

    private UsuarioResumen buscarUsuario(Integer idUsuario) {
        try {
            return usuarioFeignClient.buscarPorId(idUsuario);
        } catch (FeignException.NotFound e) {
            throw new RecursoNoEncontradoException("Usuario no encontrado");
        } catch (FeignException e) {
            throw new RuntimeException("No se pudo validar el usuario con el servicio de autenticacion: " + e.getMessage());
        }
    }

    private VarianteResumen consultarVariante(Integer idProducto, Integer idTalla) {
        try {
            VarianteResumen variante = catalogoFeignClient.consultarVariante(idProducto, idTalla);
            if (variante == null) {
                throw new RecursoNoEncontradoException("Producto o talla no encontrada");
            }
            return variante;
        } catch (FeignException.NotFound e) {
            throw new RecursoNoEncontradoException("Producto o talla no encontrada: producto " + idProducto + ", talla " + idTalla);
        } catch (FeignException e) {
            throw new RuntimeException("No se pudo consultar el stock en el servicio de catalogo: " + e.getMessage());
        }
    }

    private void descontarStock(Integer idProducto, Integer idTalla, Integer cantidad) {
        try {
            catalogoFeignClient.descontarStock(Map.of(
                    "id_producto", idProducto, "id_talla", idTalla, "cantidad", cantidad));
        } catch (FeignException.BadRequest e) {
            throw new IllegalArgumentException("Stock insuficiente para el producto ID: " + idProducto);
        } catch (FeignException.NotFound e) {
            throw new RecursoNoEncontradoException("Combinacion producto/talla no encontrada: producto " + idProducto + ", talla " + idTalla);
        } catch (FeignException e) {
            throw new RuntimeException("No se pudo descontar el stock en el servicio de catalogo: " + e.getMessage());
        }
    }

    private void reponerStock(Integer idProducto, Integer idTalla, Integer cantidad) {
        try {
            catalogoFeignClient.reponerStock(Map.of(
                    "id_producto", idProducto, "id_talla", idTalla, "cantidad", cantidad));
        } catch (FeignException e) {
            throw new RuntimeException("No se pudo reponer el stock en el servicio de catalogo: " + e.getMessage());
        }
    }

    private NotificacionVentaEvento construirEvento(Venta venta, Cliente cliente, String nombreVendedor) {
        NotificacionVentaEvento evento = new NotificacionVentaEvento();
        evento.setIdVenta(venta.getId_venta());
        evento.setNumeroComprobante(venta.getSerie() + "-" + venta.getNumero());
        evento.setIdUsuario(venta.getIdUsuario());
        evento.setNombreVendedor(nombreVendedor);
        evento.setClienteNombre(obtenerNombreCliente(cliente));
        evento.setTotal(venta.getTotal());
        evento.setFecha(venta.getFecha() != null ? venta.getFecha().toString() : null);
        return evento;
    }

    private String obtenerNombreCliente(Cliente cliente) {
        if (cliente instanceof PersonaNatural pn) {
            return pn.getNombre() + " " + pn.getApellido();
        }
        if (cliente instanceof PersonaJuridica pj) {
            return pj.getRazonSocial();
        }
        return "Cliente General";
    }

    private boolean esClienteActivo(Cliente cliente) {
        Object estado = cliente.getEstado();
        if (estado == null) {
            return false;
        }
        if (estado instanceof Boolean) {
            return (Boolean) estado;
        }
        if (estado instanceof Number) {
            return ((Number) estado).intValue() == 1;
        }
        return "true".equalsIgnoreCase(estado.toString()) || "1".equals(estado.toString());
    }

    public Venta buscarPorId(Integer id) {
        return ventaRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Venta> listarVentasPorUsuario(Integer idUsuario) {
        return ventaRepository.listarConDetallesPorUsuario(idUsuario);
    }

    @Transactional(readOnly = true)
    public List<Venta> listarVentasConsulta(LocalDate inicio, LocalDate fin) {
        if (inicio != null || fin != null) {
            LocalDate ini = inicio != null ? inicio : LocalDate.EPOCH;
            LocalDate f = fin != null ? fin : LocalDate.now();
            return ventaRepository.listarConDetallesEntreFechas(ini.atStartOfDay(), f.atTime(LocalTime.MAX));
        }
        return ventaRepository.listarConDetalles();
    }
}