package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "roles")
@Data
public class Rol {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_rol;

	@Column(nullable = false, unique = true)
	private String nombre;

}