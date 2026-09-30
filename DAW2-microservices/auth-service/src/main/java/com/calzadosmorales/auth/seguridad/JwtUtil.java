package com.calzadosmorales.auth.seguridad;

import java.util.Date;

import javax.crypto.SecretKey;

import com.calzadosmorales.auth.modelo.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

	private final SecretKey clave;
	private final long expiracionMs;

	public JwtUtil(@Value("${jwt.secret}") String secreto, @Value("${jwt.expiration}") long expiracionMs) {
		this.clave = Keys.hmacShaKeyFor(secreto.getBytes());
		this.expiracionMs = expiracionMs;
	}

	public String generarToken(Usuario usuario) {
		Date ahora = new Date();
		Date expiracion = new Date(ahora.getTime() + expiracionMs);
		return Jwts.builder()
				.subject(usuario.getUsuario())
				.claim("idUsuario", usuario.getId_usuario())
				.claim("rol", usuario.getRol() != null ? usuario.getRol().getNombre() : "")
				.issuedAt(ahora)
				.expiration(expiracion)
				.signWith(clave, Jwts.SIG.HS256)
				.compact();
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

	public long obtenerExpiracion(String token) {
		return obtenerClaims(token).getExpiration().getTime();
	}

	public boolean esValido(String token) {
		try {
			obtenerClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}