package com.calzadosmorales.auth.apiREST;

import lombok.Data;

@Data
public class LoginResponse {

	private String token;
	private String tipo = "Bearer";
	private Integer id_usuario;
	private String nombre;
	private String usuario;
	private String rol;
	private Long expiracion;

	public LoginResponse() {
	}

	public LoginResponse(String token, Integer idUsuario, String nombre, String usuario, String rol, Long expiracion) {
		this.token = token;
		this.id_usuario = idUsuario;
		this.nombre = nombre;
		this.usuario = usuario;
		this.rol = rol;
		this.expiracion = expiracion;
	}
}