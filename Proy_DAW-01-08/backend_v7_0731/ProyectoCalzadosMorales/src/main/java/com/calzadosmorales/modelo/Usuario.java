package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "usuarios")
@Data
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_usuario;

	@Column(nullable = false)
	private String nombre;

	@Column(nullable = false, unique = true)
	private String usuario;

	@Column(nullable = false)
	private String clave;

	@Column(nullable = false)
	private Boolean estado;

	@ManyToOne
	@JoinColumn(name = "id_rol", nullable = false)
	private Rol rol;

	public Usuario() {
	}

}
