package com.calzadosmorales.sales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.sales.modelo.PersonaNatural;

public interface IPersonaNaturalRepositorio extends JpaRepository<PersonaNatural, Integer> {

    PersonaNatural findByDni(String dni);
}