package com.calzadosmorales.sales.integracion.dto;

import lombok.Data;

@Data
public class UsuarioResumen {

	private Integer id_usuario;
	private String nombre;
	private String usuario;
	private Boolean estado;

	public UsuarioResumen() {
	}
}