package com.calzadosmorales.auth.seguridad;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFiltro extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String header = request.getHeader("Authorization");

		if (header != null && header.startsWith("Bearer ")) {
			String token = header.substring(7);
			try {
				Claims claims = jwtUtil.obtenerClaims(token);
				String usuario = claims.getSubject();
				String rol = claims.get("rol", String.class);

				if (usuario != null && SecurityContextHolder.getContext().getAuthentication() == null) {
					List<GrantedAuthority> autoridades = new ArrayList<>();
					if (rol != null && !rol.isBlank()) {
						autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol.toUpperCase()));
					}
					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
							usuario, null, autoridades);
					SecurityContextHolder.getContext().setAuthentication(authToken);
				}
			} catch (Exception e) {
				// Token invalido, malformado o expirado: no se establece autenticacion.
				SecurityContextHolder.clearContext();
			}
		}

		filterChain.doFilter(request, response);
	}
}