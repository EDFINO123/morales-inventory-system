package com.calzadosmorales.catalog.seguridad;

import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtUtilTest {

	private static final String SECRETO = "clave-secreta-de-prueba-longitud-suficiente-para-hs256-1234567890";

	@Test
	void validaTokenEmitidoPorAuthService() {
		SecretKey clave = Keys.hmacShaKeyFor(SECRETO.getBytes());
		String token = Jwts.builder()
				.subject("admin")
				.claim("idUsuario", 1)
				.claim("rol", "Administrador")
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + 3600000))
				.signWith(clave, Jwts.SIG.HS256)
				.compact();

		JwtUtil jwtUtil = new JwtUtil(SECRETO);

		Assertions.assertEquals("admin", jwtUtil.extraerUsuario(token));
		Assertions.assertEquals("Administrador", jwtUtil.extraerRol(token));
		Assertions.assertEquals(3, token.split("\\.").length);
	}

	@Test
	void tokenAlteradoLanzaExcepcion() {
		SecretKey clave = Keys.hmacShaKeyFor(SECRETO.getBytes());
		String token = Jwts.builder()
				.subject("admin")
				.signWith(clave, Jwts.SIG.HS256)
				.compact();
		String alterado = token.substring(0, token.length() - 2) + "xx";

		JwtUtil jwtUtil = new JwtUtil(SECRETO);
		Assertions.assertThrows(Exception.class, () -> jwtUtil.obtenerClaims(alterado));
	}
}