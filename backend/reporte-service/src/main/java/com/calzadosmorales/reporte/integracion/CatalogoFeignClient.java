package com.calzadosmorales.reporte.integracion;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.calzadosmorales.reporte.integracion.dto.ProductoResumen;

@FeignClient(name = "catalog-service")
public interface CatalogoFeignClient {

    @GetMapping("/api/productos")
    List<ProductoResumen> listarProductos();
}