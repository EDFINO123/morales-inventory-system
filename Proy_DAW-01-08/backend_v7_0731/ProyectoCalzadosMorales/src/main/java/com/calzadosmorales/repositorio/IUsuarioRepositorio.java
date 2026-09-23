package com.calzadosmorales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.modelo.Rol;
import com.calzadosmorales.modelo.Usuario;

public interface IUsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    Usuario findByUsuario(String usuario); 
    
    Usuario findByNombreAndRol(String nombre, Rol rol);
}