package com.calzadosmorales.servicio;

import com.calzadosmorales.modelo.Venta;
import com.calzadosmorales.modelo.DetalleVenta;
import com.calzadosmorales.modelo.ProductoTalla;
import com.calzadosmorales.repositorio.IVentaRepositorio;
import com.calzadosmorales.repositorio.IProductoTallaRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VentaServicio {

    @Autowired
    private IVentaRepositorio ventaRepository;

    @Autowired
    private IProductoTallaRepositorio productoTallaRepository;
    
    @Autowired
    private IVentaRepositorio ventaRepositorio;

    @Transactional
    public Venta registrarVenta(Venta venta) {
        for (DetalleVenta detalle : venta.getDetalles()) {
            ProductoTalla pt = detalle.getProductoTalla();
            
            if (pt == null) {
                throw new RuntimeException("Alerta: La variante de la talla es nula.");
            }
            
            if (pt.getStock() < detalle.getCantidad()) {
                throw new RuntimeException(" Alerta: Stock insuficiente para el calzado seleccionado.");
            }

            pt.setStock(pt.getStock() - detalle.getCantidad());
            productoTallaRepository.save(pt);
            
            detalle.setVenta(venta);
        }
        
        Venta ventaGuardada = ventaRepository.save(venta);

        return ventaGuardada;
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
        return ventaRepositorio.listarMisVentasReporte(idUsuario);
    }
}