package com.calzadosmorales.sales.seguridad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;

/**
 * Resuelve el actor autenticado (idUsuario y rol) a partir del JWT ya
 * validado por {@link JwtFiltro}. Nunca se confia en datos enviados por el
 * cliente (body/query/header arbitrarios): el idUsuario y el rol se leen
 * exclusivamente del token firmado.
 */
@Component
public class ActorSeguridad {

	@Autowired
	private JwtUtil jwtUtil;

	public Actor obtener(String authorizationHeader) {
		Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
		if (autenticacion == null || !autenticacion.isAuthenticated()) {
			throw new SecurityException("Solicitud no autenticada");
		}

		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			throw new SecurityException("Token de autenticacion ausente o malformado");
		}

		Claims claims = jwtUtil.obtenerClaims(authorizationHeader.substring(7));
		Integer idUsuario = claims.get("idUsuario", Integer.class);
		String rol = claims.get("rol", String.class);

		if (idUsuario == null) {
			throw new SecurityException("El token no contiene el id de usuario");
		}
		return new Actor(idUsuario, rol);
	}

	public record Actor(Integer idUsuario, String rol) {

		public boolean esAdministrador() {
			return rol != null && "Administrador".equalsIgnoreCase(rol.trim());
		}

		public boolean esVendedor() {
			return rol != null && "Vendedor".equalsIgnoreCase(rol.trim());
		}
	}
}
