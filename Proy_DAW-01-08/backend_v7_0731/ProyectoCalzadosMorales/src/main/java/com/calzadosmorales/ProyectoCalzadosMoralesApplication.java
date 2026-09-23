package com.calzadosmorales;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.calzadosmorales.modelo.Usuario;
import com.calzadosmorales.repositorio.IUsuarioRepositorio;

@SpringBootApplication
public class ProyectoCalzadosMoralesApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProyectoCalzadosMoralesApplication.class, args);
	}
	
	

}
