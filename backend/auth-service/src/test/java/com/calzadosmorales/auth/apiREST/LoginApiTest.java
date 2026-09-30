package com.calzadosmorales.auth.apiREST;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class LoginApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	private String login(String usuario, String clave) throws Exception {
		MvcResult resultado = mockMvc.perform(post("/api/usuarios/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode node = objectMapper.readTree(resultado.getResponse().getContentAsString());
		return node.get("token").asText();
	}

	@Test
	void loginCorrectoDevuelveJwt() throws Exception {
		MvcResult resultado = mockMvc.perform(post("/api/usuarios/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"usuario\":\"admin\",\"clave\":\"admin123\"}"))
				.andExpect(status().isOk())
				.andReturn();

		JsonNode node = objectMapper.readTree(resultado.getResponse().getContentAsString());
		org.junit.jupiter.api.Assertions.assertTrue(node.get("token").asText().length() > 20);
		org.junit.jupiter.api.Assertions.assertEquals("Bearer", node.get("tipo").asText());
		org.junit.jupiter.api.Assertions.assertEquals("admin", node.get("usuario").asText());
		org.junit.jupiter.api.Assertions.assertEquals("Administrador", node.get("rol").asText());
	}

	@Test
	void loginIncorrectoDevuelve401() throws Exception {
		mockMvc.perform(post("/api/usuarios/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"usuario\":\"admin\",\"clave\":\"clave-mala\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void endpointProtegidoSinTokenDevuelve401() throws Exception {
		mockMvc.perform(get("/api/usuarios"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void endpointProtegidoConTokenFunciona() throws Exception {
		String token = login("admin", "admin123");
		mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
	}

	@Test
	void operacionAdministrativaRechazadaParaVendedor() throws Exception {
		String tokenVendedor = login("vendedor", "vendedor123");
		mockMvc.perform(post("/api/usuarios")
				.header("Authorization", "Bearer " + tokenVendedor)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Alguien\",\"usuario\":\"alguien\",\"clave\":\"clave1234\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void tokenInvalidoEnEndpointProtegidoDevuelve401() throws Exception {
		mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer token-que-no-existe"))
				.andExpect(status().isUnauthorized());
	}
}