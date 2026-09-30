package com.calzadosmorales.catalog.seguridad;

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
				// Catalogo publico (vitrina de la tienda): listar productos y maestros
				.requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/tallas/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/colores/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/materiales/**").permitAll()
				// Gestion de stock: consumida internamente por sales-service via Feign
				.requestMatchers("/api/stock/**").authenticated()
				// Operaciones administrativas de productos y maestros: solo ADMINISTRADOR
				.requestMatchers(HttpMethod.POST, "/api/productos/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.POST, "/api/tallas/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.PUT, "/api/tallas/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.DELETE, "/api/tallas/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.POST, "/api/categorias/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.POST, "/api/colores/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.PUT, "/api/colores/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.DELETE, "/api/colores/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.POST, "/api/materiales/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.PUT, "/api/materiales/**").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.DELETE, "/api/materiales/**").hasRole("ADMINISTRADOR")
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