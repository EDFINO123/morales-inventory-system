package com.calzadosmorales.sales.repositorio;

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
}