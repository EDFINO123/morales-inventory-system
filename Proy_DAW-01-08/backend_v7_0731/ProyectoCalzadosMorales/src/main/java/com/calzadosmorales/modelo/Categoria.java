package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "categorias")
@Data
public class Categoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) 
	private Integer id_categoria;

	@Column(nullable = false, unique = true)
	private String nombre;

	private Boolean estado;

	public Categoria() {
	}

	public Categoria(Integer id_categoria, String nombre, Boolean estado) {
		super();
		this.id_categoria = id_categoria;
		this.nombre = nombre;
		this.estado = estado;
	}

}