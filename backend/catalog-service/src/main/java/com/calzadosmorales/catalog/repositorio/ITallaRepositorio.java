package com.calzadosmorales.catalog.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.catalog.modelo.Talla;

public interface ITallaRepositorio extends JpaRepository<Talla, Integer> {

    Talla findByNombre(String nombre);

    List<Talla> findByEstado(Boolean estado);
}