package com.calzadosmorales.catalog.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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