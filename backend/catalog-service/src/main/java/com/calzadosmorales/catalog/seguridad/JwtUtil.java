package com.calzadosmorales.catalog.seguridad;

import java.util.Date;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

	private final SecretKey clave;

	public JwtUtil(@Value("${jwt.secret}") String secreto) {
		this.clave = Keys.hmacShaKeyFor(secreto.getBytes());
	}

	public Claims obtenerClaims(String token) {
		return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
	}

	public String extraerUsuario(String token) {
		return obtenerClaims(token).getSubject();
	}

	public String extraerRol(String token) {
		return obtenerClaims(token).get("rol", String.class);
	}
}