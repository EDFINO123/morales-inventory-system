package com.calzadosmorales.auth.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.auth.modelo.Rol;

public interface IRolRepositorio extends JpaRepository<Rol, Integer> {

}