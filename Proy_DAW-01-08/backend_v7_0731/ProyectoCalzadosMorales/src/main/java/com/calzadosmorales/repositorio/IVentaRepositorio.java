package com.calzadosmorales.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.calzadosmorales.modelo.Venta;

import jakarta.transaction.Transactional;

public interface IVentaRepositorio extends JpaRepository<Venta, Integer> {  

    // METODOS BASADOS EN STORED PROCEDURES (reportes/dashboard/anulacion).
    // Se mantienen para no romper el monolito; se retiraran junto con
    // los SP cuando se separen los dominios en microservicios.
    @Query(value = "CALL sp_VentasMesVendedor(:id)", nativeQuery = true)
    Double getVentasMes(@Param("id") int idVendedor);

    @Query(value = "CALL sp_ComisionMesVendedor(:id)", nativeQuery = true)
    Double getComisionMes(@Param("id") int idVendedor);

    @Query(value = "CALL sp_ParesVendidosVendedor(:id)", nativeQuery = true)
    Integer getParesVendidos(@Param("id") int idVendedor);

    @Query(value = "CALL sp_ProductoEstrellaVendedor(:id)", nativeQuery = true)
    String getProductoEstrella(@Param("id") int idVendedor);

    @Query(value = "CALL sp_MiMejorCliente(:idVendedor)", nativeQuery = true)
    String getMejorCliente(@Param("idVendedor") int idVendedor);

    @Query(value = "CALL sp_RendimientoVendedorComparativo(:id)", nativeQuery = true)
    List<Object[]> getRendimientoComparativo(@Param("id") int idVendedor);

    @Query(value = "CALL sp_VentasPorGeneroVendedor(:id)", nativeQuery = true)
    List<Object[]> getVentasPorGenero(@Param("id") int idVendedor);

    @Query(value = "CALL sp_MisUltimosSieteClientes(:id)", nativeQuery = true)
    List<Object[]> getUltimosSieteClientes(@Param("id") int idVendedor);  

    @Query(value = "CALL sp_AdminCajaHoy()", nativeQuery = true)
    Double getAdminCajaHoy();

    @Query(value = "CALL sp_AdminStockCritico()", nativeQuery = true)
    Integer getAdminStockCritico();

    @Query(value = "CALL sp_AdminClientesNuevosMes()", nativeQuery = true)
    Integer getAdminClientesNuevosMes();

    @Query(value = "CALL sp_AdminCantidadVentasHoy()", nativeQuery = true)
    Integer getAdminCantidadVentasHoy();

    @Query(value = "CALL sp_AdminTicketPromedio()", nativeQuery = true)
    Double getAdminTicketPromedio();

    @Query(value = "CALL sp_AdminVentasSemanales()", nativeQuery = true)
    List<Object[]> getAdminVentasSemanales();

    @Query(value = "CALL sp_AdminStockPorCategoria()", nativeQuery = true)
    List<Object[]> getAdminStockPorCategoria();

    @Query(value = "CALL sp_AdminTopCincoVendedores()", nativeQuery = true)
    List<Object[]> getAdminTopCincoVendedores();

    @Query(value = "CALL sp_ListarMisVentas(:id)", nativeQuery = true)
    List<Object[]> listarMisVentas(@Param("id") int idUsuario);

    @Query(value = "CALL sp_TotalVendidoHoyVendedor(:id)", nativeQuery = true)
    Double totalVendidoHoyVendedor(@Param("id") int idUsuario);

    @Query(value = "CALL sp_VendedorClientesPorRecuperar(:id)", nativeQuery = true)
    List<Object[]> clientesPorRecuperar(@Param("id") int idUsuario);

    @Query(value = "CALL sp_AdminHistorialGeneralVentas()", nativeQuery = true)
    List<Object[]> adminHistorialGeneral();

    @Query(value = "CALL sp_AdminReporteVentasPorFechas(:ini, :fin)", nativeQuery = true)
    List<Object[]> adminReporteFechas(@Param("ini") String inicio, @Param("fin") String fin);

    @Query(value = "CALL sp_AdminSumatoriaVentasRango(:ini, :fin)", nativeQuery = true)
    Double adminSumatoriaRango(@Param("ini") String inicio, @Param("fin") String fin);

    @Query(value = "CALL sp_AdminAnalisisHorarioVentas()", nativeQuery = true)
    List<Object[]> adminAnalisisHorario();
   
    boolean existsByCodigoSincronizacion(String codigoSincronizacion);

    @Query(value = "SELECT MAX(CAST(numero AS UNSIGNED)) FROM venta WHERE serie = :serie", nativeQuery = true)
    Integer findMaxCorrelativoBySerie(@Param("serie") String serie);
    
    @Query(value = "CALL sp_AdminReporteStockValorizado()", nativeQuery = true)
    List<Object[]> obtenerStockValorizadoReporte();
    
    @Query(value = "CALL sp_AdminReporteRendimientoVendedores()", nativeQuery = true)
    List<Object[]> obtenerRendimientoVendedoresReporte();
    
    @Query(value = "CALL sp_AdminReporteClientesFrecuentes()", nativeQuery = true)
    List<Object[]> obtenerClientesFrecuentesReporte();
    
    @Query(value = "CALL sp_AdminReporteRotacionProductos()", nativeQuery = true)
    List<Object[]> obtenerRotacionProductosReporte();

    @Query(value = "CALL sp_ListarMisVentas(:idUsuario)", nativeQuery = true)
    List<Object[]> listarMisVentasReporte(@Param("idUsuario") int idUsuario);
    
    @Query(value = "CALL sp_StockMultiTallaDinamico()", nativeQuery = true)
    List<Object[]> obtenerStockMultiTallaDinamico();

   
    @Query(value = "SELECT imagen_url FROM producto_imagen WHERE id_producto = :idProducto", nativeQuery = true)
    List<String> obtenerImagenesPorProducto(@Param("idProducto") int idProducto);
    
    
    @Query(value = "CALL sp_ComisionCicloVendedor(:id)", nativeQuery = true)
    List<Object[]> getComisionCicloDetalle(@Param("id") int idVendedor);
    
    @Query(value = "CALL sp_MisClientesCaptados(:id)", nativeQuery = true)
    List<Object[]> obtenerMisClientesCaptados(@Param("id") int idVendedor);
    
    @Query(value = "CALL sp_ResumenClienteVendedor(:idVendedor, :idCliente)", nativeQuery = true)
    List<Object[]> obtenerResumenClienteVendedor(@Param("idVendedor") int idVendedor, @Param("idCliente") int idCliente);
    
    @Query(value = "CALL sp_MiHistorialComprobantes(:idVendedor)", nativeQuery = true)
    List<Object[]> obtenerHistorialComprobantes(@Param("idVendedor") int idVendedor);

    @Query(value = "CALL sp_DetalleComprobante(:idVenta)", nativeQuery = true)
    List<Object[]> obtenerDetalleComprobante(@Param("idVenta") int idVenta);

    @Modifying
    @Transactional
    @Query(value = "CALL sp_AnularVenta(:idVenta, :motivo)", nativeQuery = true)
    void ejecutarAnulacion(@Param("idVenta") int idVenta, @Param("motivo") String motivo);
    
    @Modifying
    @Transactional
    @Query(value = "UPDATE venta v SET v.estado = 'ANULADO' WHERE v.id_venta = :idVenta", nativeQuery = true)
    void actualizarEstadoVentaAnulada(@Param("idVenta") int idVenta);
    
}