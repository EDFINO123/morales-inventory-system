package com.calzadosmorales.reporte.seguridad;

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
				// Panel de vendedor: accesos puntuales ANTES de las reglas generales de ADMIN.
				.requestMatchers(HttpMethod.GET, "/api/dashboard/vendedor/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				.requestMatchers(HttpMethod.GET, "/api/reportes/json/mis-clientes/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				.requestMatchers(HttpMethod.GET, "/api/reportes/excel/mis-ventas/**").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
				// Dashboards y reportes: consumo gerencial exclusivo del administrador
				.requestMatchers(HttpMethod.GET, "/api/dashboard/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.GET, "/api/reportes/**").hasRole("ADMINISTRADOR")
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