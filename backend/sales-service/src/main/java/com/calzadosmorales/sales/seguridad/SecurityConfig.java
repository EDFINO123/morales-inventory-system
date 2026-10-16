package com.calzadosmorales.sales.seguridad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private JwtFiltro jwtFiltro;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(c -> c.disable())
			.cors(Customizer.withDefaults())
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.httpBasic(c -> c.disable())
			.formLogin(c -> c.disable())
			.exceptionHandling(e -> e
				.authenticationEntryPoint((req, res, ex) -> resucitarJson(res, 401, "No autorizado"))
				.accessDeniedHandler((req, res, ex) -> resucitarJson(res, 403, "No tiene permisos para esta operacion")))
			.authorizeHttpRequests(auth -> auth
				// Los dispatch de tipo ERROR (reenvio a /error tras una excepcion) NO
				// deben exigir autenticacion: el JwtFiltro no participa en ese dispatch,
				// por lo que sin esta regla cualquier error real (500/503/404) terminaba
				// convertido falsamente en 401 "No autorizado".
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				// Ventas: operacion de negocio para vendedor o administrador
				.requestMatchers(HttpMethod.POST, "/api/ventas").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				.requestMatchers(HttpMethod.GET, "/api/ventas/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				.requestMatchers(HttpMethod.PATCH, "/api/ventas/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				// Gestion de personas (clientes): vendedor o administrador
				.requestMatchers(HttpMethod.POST, "/api/personas-*/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				.requestMatchers(HttpMethod.PUT, "/api/personas-*/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				.requestMatchers(HttpMethod.DELETE, "/api/personas-*/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				// Resto: cualquier usuario autenticado
				.anyRequest().authenticated())
			.addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	private void resucitarJson(jakarta.servlet.http.HttpServletResponse res, int estado, String mensaje) throws java.io.IOException {
		res.setStatus(estado);
		res.setContentType("application/json;charset=UTF-8");
		res.getWriter().write("{\"error\":\"" + mensaje + "\"}");
		res.getWriter().flush();
	}
}