package com.calzadosmorales.auth.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.auth.modelo.Rol;
import com.calzadosmorales.auth.modelo.Usuario;

public interface IUsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    Usuario findByUsuario(String usuario);

    Usuario findByNombreAndRol(String nombre, Rol rol);
}