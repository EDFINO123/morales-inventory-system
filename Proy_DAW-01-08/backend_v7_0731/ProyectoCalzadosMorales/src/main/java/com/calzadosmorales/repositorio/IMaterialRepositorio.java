package com.calzadosmorales.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.modelo.Material;

public interface IMaterialRepositorio extends JpaRepository<Material, Integer> {
    Material findByNombre(String nombre);
    
    List<Material> findByEstado(Boolean estado);
}