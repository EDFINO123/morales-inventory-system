package com.calzadosmorales.auth.seguridad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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
				.requestMatchers(HttpMethod.POST, "/api/usuarios/login").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/usuarios/*").authenticated()
				.requestMatchers(HttpMethod.GET, "/api/usuarios").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.POST, "/api/usuarios").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.PUT, "/api/usuarios/*").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.DELETE, "/api/usuarios/*").hasRole("ADMINISTRADOR")
				.requestMatchers(HttpMethod.GET, "/api/roles").authenticated()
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