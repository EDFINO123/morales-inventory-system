package com.calzadosmorales.sales.servicio;

import com.calzadosmorales.sales.excepcion.ClienteInactivoException;
import com.calzadosmorales.sales.excepcion.RecursoNoEncontradoException;
import com.calzadosmorales.sales.modelo.Cliente;
import com.calzadosmorales.sales.modelo.DetalleVenta;
import com.calzadosmorales.sales.modelo.Venta;
import com.calzadosmorales.sales.repositorio.IClienteRepositorio;
import com.calzadosmorales.sales.repositorio.IVentaRepositorio;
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

    // NOTA: la validacion y descuento de stock NO se hace aqui (pertenece a
    // catalog-service). En la integracion, catalog-service se invocara via
    // cliente Feign/REST antes de guardar la venta.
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

        BigDecimal totalVenta = BigDecimal.ZERO;
        for (DetalleVenta detalle : detalles) {
            if (detalle.getIdProducto() == null) {
                throw new IllegalArgumentException("Cada detalle debe indicar id_producto");
            }

            Integer cantidad = detalle.getCantidad();
            if (cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
            }

            if (detalle.getPrecio() == null) {
                detalle.setPrecio(BigDecimal.ZERO);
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

    public List<Venta> listarVentasPorUsuario(Integer idUsuario) {
        return ventaRepository.findByIdUsuario(idUsuario);
    }
}