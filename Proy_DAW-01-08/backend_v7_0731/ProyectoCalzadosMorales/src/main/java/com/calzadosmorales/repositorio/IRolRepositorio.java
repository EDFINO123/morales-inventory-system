package com.calzadosmorales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.modelo.Rol;

public interface IRolRepositorio extends JpaRepository<Rol, Integer> {
 
}