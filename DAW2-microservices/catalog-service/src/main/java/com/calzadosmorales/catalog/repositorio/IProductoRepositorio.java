package com.calzadosmorales.catalog.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.calzadosmorales.catalog.modelo.Producto;

public interface IProductoRepositorio extends JpaRepository<Producto, Integer> {

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM Producto p WHERE p.nombre = :nombre AND p.color.id_color = :idColor")
    boolean existsByNombreYColorId(@Param("nombre") String nombre, @Param("idColor") Integer idColor);

    // NOTA: los metodos consultaStockFiltros (sp_ConsultaStockFiltros) y
    // productosEstancados (sp_VendedorProductosEstancados) NO se migran a este
    // microservicio porque dependen de stored procedures de calzados_morales_db.
}