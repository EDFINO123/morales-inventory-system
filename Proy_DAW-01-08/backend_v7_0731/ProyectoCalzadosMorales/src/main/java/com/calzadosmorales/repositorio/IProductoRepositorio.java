package com.calzadosmorales.repositorio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.calzadosmorales.modelo.Producto;

public interface IProductoRepositorio extends JpaRepository<Producto, Integer> {

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM Producto p WHERE p.nombre = :nombre AND p.color.id_color = :idColor")
    boolean existsByNombreYColorId(@Param("nombre") String nombre, @Param("idColor") Integer idColor);

    // METODO BASADO EN STORED PROCEDURE (consulta de stock con filtros).
    @Query(value = "CALL sp_ConsultaStockFiltros(:idCat, :talla)", nativeQuery = true)
    List<Object[]> consultaStockFiltros(@Param("idCat") int idCat, @Param("talla") String talla);

    @Query(value = "CALL sp_VendedorProductosEstancados()", nativeQuery = true)
    List<Object[]> productosEstancados();
}