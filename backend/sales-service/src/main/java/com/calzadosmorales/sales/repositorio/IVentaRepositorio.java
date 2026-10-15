package com.calzadosmorales.sales.repositorio;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.calzadosmorales.sales.modelo.Venta;

public interface IVentaRepositorio extends JpaRepository<Venta, Integer> {

    // NOTA: los metodos basados en stored procedures (CALL sp_*) NO se migran.
    // Las queries hacia producto_imagen (dominio catalog) tampoco.

    boolean existsByCodigoSincronizacion(String codigoSincronizacion);

    @Query(value = "SELECT MAX(CAST(numero AS UNSIGNED)) FROM venta WHERE serie = :serie", nativeQuery = true)
    Integer findMaxCorrelativoBySerie(@Param("serie") String serie);

    List<Venta> findByIdUsuario(Integer idUsuario);

    // Consulta enriquecida para "Mis ventas" / "Historial": trae detalles y cliente
    // resueltos para poder mapear la respuesta completa sin cargas perezosas.
    @Query("SELECT DISTINCT v FROM Venta v LEFT JOIN FETCH v.detalles LEFT JOIN FETCH v.cliente "
            + "WHERE v.idUsuario = :idUsuario ORDER BY v.fecha DESC")
    List<Venta> listarConDetallesPorUsuario(@Param("idUsuario") Integer idUsuario);

    // Consulta para reportes (reporte-service): enruta la coleccion detalles
    // para evitar LazyInitializationException fuera de la transaccion.
    @Query("SELECT v FROM Venta v LEFT JOIN FETCH v.detalles WHERE v.fecha BETWEEN :inicio AND :fin ORDER BY v.fecha DESC")
    List<Venta> listarConDetallesEntreFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT v FROM Venta v LEFT JOIN FETCH v.detalles ORDER BY v.fecha DESC")
    List<Venta> listarConDetalles();
}