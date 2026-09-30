package com.calzadosmorales.catalog.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "tallas")
@Data
public class Talla {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_talla;

	@Column(nullable = false, unique = true)
	private String nombre;

	@Column(nullable = false)
	private Boolean estado;

	public Talla() {
	}

	public Talla(Integer id_talla, String nombre, Boolean estado) {
		this.id_talla = id_talla;
		this.nombre = nombre;
		this.estado = estado;
	}
}