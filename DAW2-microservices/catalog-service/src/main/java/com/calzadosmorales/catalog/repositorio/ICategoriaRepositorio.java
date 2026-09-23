package com.calzadosmorales.catalog.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.catalog.modelo.Categoria;

public interface ICategoriaRepositorio extends JpaRepository<Categoria, Integer> {

    Categoria findByNombre(String nombre);

    List<Categoria> findByEstado(Boolean estado);

    @Query("SELECT DISTINCT c FROM Producto p JOIN p.categoria c WHERE c.estado = true AND p.estado = true")
    List<Categoria> findCategoriasConProductosActivos();
}