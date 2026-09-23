package com.calzadosmorales.sales.integracion;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.calzadosmorales.sales.integracion.dto.UsuarioResumen;

@FeignClient(name = "auth-service", url = "${auth.url}")
public interface UsuarioFeignClient {

    @GetMapping("/api/usuarios/{id}")
    UsuarioResumen buscarPorId(@PathVariable("id") Integer id);
}