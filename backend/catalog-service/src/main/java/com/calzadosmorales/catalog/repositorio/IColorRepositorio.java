package com.calzadosmorales.catalog.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.catalog.modelo.Color;

public interface IColorRepositorio extends JpaRepository<Color, Integer> {

    Color findByNombre(String nombre);

    List<Color> findByEstado(Boolean estado);
}