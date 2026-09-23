package com.calzadosmorales.servicio;

import com.calzadosmorales.excepcion.ClienteInactivoException;
import com.calzadosmorales.excepcion.RecursoNoEncontradoException;
import com.calzadosmorales.modelo.Cliente;
import com.calzadosmorales.modelo.DetalleVenta;
import com.calzadosmorales.modelo.ProductoTalla;
import com.calzadosmorales.modelo.Usuario;
import com.calzadosmorales.modelo.Venta;
import com.calzadosmorales.repositorio.IClienteRepositorio;
import com.calzadosmorales.repositorio.IUsuarioRepositorio;
import com.calzadosmorales.repositorio.IVentaRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VentaServicio {

    @Autowired
    private IVentaRepositorio ventaRepository;

    @Autowired
    private IClienteRepositorio clienteRepository;

    @Autowired
    private IUsuarioRepositorio usuarioRepository;

    // Acceso al stock del catálogo encapsulado en ProductoServicio.
    // Mientras estemos en el monolito se invoca directo; posteriormente
    // se sustituirá por un cliente Feign hacia catalog-service.
    @Autowired
    private ProductoServicio productoServicio;

    @Transactional(rollbackFor = Exception.class)
    public Venta registrarVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }
        if (venta.getCliente() == null || venta.getCliente().getId_cliente() == null) {
            throw new IllegalArgumentException("id_cliente es requerido");
        }
        if (venta.getUsuario() == null || venta.getUsuario().getId_usuario() == null) {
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

        Usuario usuario = usuarioRepository.findById(venta.getUsuario().getId_usuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        venta.setCliente(cliente);
        venta.setUsuario(usuario);
        venta.setFecha(LocalDateTime.now());
        venta.setEstado("REGISTRADA");

        String tipoComp = venta.getTipoComprobante() != null ? venta.getTipoComprobante() : "Boleta";
        venta.setTipoComprobante(tipoComp);
        String serie = "Factura".equalsIgnoreCase(tipoComp) ? "F001" : "B001";
        venta.setSerie(serie);

        Integer ultimoCorrelativo = ventaRepository.findMaxCorrelativoBySerie(serie);
        int siguienteCorrelativo = (ultimoCorrelativo != null) ? ultimoCorrelativo + 1 : 1;
        venta.setNumero(String.format("%06d", siguienteCorrelativo));

        BigDecimal totalVenta = BigDecimal.ZERO;
        for (DetalleVenta detalle : detalles) {
            ProductoTalla ptReferencia = detalle.getProductoTalla();
            if (ptReferencia == null || ptReferencia.getId() == null
                    || ptReferencia.getId().getId_producto() == null || ptReferencia.getId().getId_talla() == null) {
                throw new IllegalArgumentException("Cada detalle debe indicar id_producto e id_talla");
            }

            Integer idProducto = ptReferencia.getId().getId_producto();
            Integer idTalla = ptReferencia.getId().getId_talla();
            Integer cantidad = detalle.getCantidad();
            if (cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
            }

            // Valida que la variante exista, que haya stock suficiente y descuenta (dominio catálogo).
            ProductoTalla pt = productoServicio.descontarStock(idProducto, idTalla, cantidad);

            detalle.setProductoTalla(pt);
            if (detalle.getPrecio() == null) {
                detalle.setPrecio(pt.getProducto() == null ? BigDecimal.ZERO : pt.getProducto().getPrecio());
            }
            detalle.setSubtotal(detalle.getPrecio().multiply(new BigDecimal(cantidad)));
            totalVenta = totalVenta.add(detalle.getSubtotal());
            detalle.setVenta(venta);
        }
        venta.setTotal(totalVenta);

        return ventaRepository.save(venta);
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

    public List<Object[]> listarMisVentas(Integer idUsuario) {
        return ventaRepository.listarMisVentas(idUsuario);
    }

    public Double totalVendidoHoyVendedor(Integer idUsuario) {
        Double total = ventaRepository.totalVendidoHoyVendedor(idUsuario);
        return total != null ? total : 0.0;
    }

    public List<Object[]> clientesPorRecuperar(Integer idUsuario) {
        return ventaRepository.clientesPorRecuperar(idUsuario);
    }

    public List<Object[]> obtenerHistorialGeneralAdmin() {
        return ventaRepository.adminHistorialGeneral();
    }

    public List<Object[]> obtenerReporteFechas(String inicio, String fin) {
        return ventaRepository.adminReporteFechas(inicio, fin);
    }

    public Double obtenerSumatoriaRango(String inicio, String fin) {
        Double sumatoria = ventaRepository.adminSumatoriaRango(inicio, fin);
        return sumatoria != null ? sumatoria : 0.0;
    }

    public List<Object[]> obtenerAnalisisHorario() {
        return ventaRepository.adminAnalisisHorario();
    }

    public List<Object[]> listarVentasPorUsuario(int idUsuario) {
        return ventaRepository.listarMisVentasReporte(idUsuario);
    }
}