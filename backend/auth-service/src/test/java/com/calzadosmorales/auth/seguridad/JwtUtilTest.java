package com.calzadosmorales.auth.seguridad;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.calzadosmorales.auth.modelo.Rol;
import com.calzadosmorales.auth.modelo.Usuario;

class JwtUtilTest {

	private static final String SECRETO = "clave-secreta-de-prueba-longitud-suficiente-para-hs256-1234567890";

	@Test
	void generaYValidaTokenConClaims() {
		JwtUtil jwtUtil = new JwtUtil(SECRETO, 3600000);
		Usuario usuario = new Usuario();
		usuario.setId_usuario(1);
		usuario.setUsuario("admin");
		Rol rol = new Rol();
		rol.setNombre("Administrador");
		usuario.setRol(rol);

		String token = jwtUtil.generarToken(usuario);

		Assertions.assertNotNull(token);
		Assertions.assertTrue(jwtUtil.esValido(token));
		Assertions.assertEquals("admin", jwtUtil.extraerUsuario(token));
		Assertions.assertEquals("Administrador", jwtUtil.extraerRol(token));
		Assertions.assertEquals(1, jwtUtil.obtenerClaims(token).get("idUsuario", Integer.class));
	}

	@Test
	void tokenAlteradoEsInvalido() {
		JwtUtil jwtUtil = new JwtUtil(SECRETO, 3600000);
		Usuario usuario = new Usuario();
		usuario.setUsuario("admin");

		String token = jwtUtil.generarToken(usuario);
		String alterado = token.substring(0, token.length() - 2) + "xx";

		Assertions.assertFalse(jwtUtil.esValido(alterado));
	}

	@Test
	void tokenExpiradoEsInvalido() throws Exception {
		JwtUtil jwtUtil = new JwtUtil(SECRETO, 1);
		Usuario usuario = new Usuario();
		usuario.setUsuario("admin");

		String token = jwtUtil.generarToken(usuario);
		Thread.sleep(50);
		Assertions.assertFalse(jwtUtil.esValido(token));
	}
}