package com.calzadosmorales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.modelo.PersonaNatural;

public interface IPersonaNaturalRepositorio extends JpaRepository<PersonaNatural, Integer> {
	
    PersonaNatural findByDni(String dni);
}