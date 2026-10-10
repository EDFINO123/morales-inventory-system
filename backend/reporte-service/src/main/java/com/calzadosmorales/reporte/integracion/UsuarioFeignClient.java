package com.calzadosmorales.reporte.integracion;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "auth-service")
public interface UsuarioFeignClient {

    @GetMapping("/api/usuarios")
    List<Map<String, Object>> listarUsuarios();
}