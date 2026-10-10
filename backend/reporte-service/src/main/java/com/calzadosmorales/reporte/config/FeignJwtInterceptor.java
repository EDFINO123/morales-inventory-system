package com.calzadosmorales.reporte.config;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;
import feign.RequestTemplate;

@Component
public class FeignJwtInterceptor implements RequestInterceptor {

	@Override
	public void apply(RequestTemplate requestTemplate) {
		ServletRequestAttributes atributos = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (atributos != null && atributos.getRequest() != null) {
			String authorization = atributos.getRequest().getHeader("Authorization");
			if (authorization != null && authorization.startsWith("Bearer ")) {
				requestTemplate.header("Authorization", authorization);
			}
		}
	}
}