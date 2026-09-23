package com.calzadosmorales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.modelo.PersonaJuridica;

public interface IPersonaJuridicaRepositorio extends JpaRepository<PersonaJuridica, Integer> {
	
    PersonaJuridica findByRuc(String ruc);
    PersonaJuridica findByRazonSocial(String razonSocial);
}