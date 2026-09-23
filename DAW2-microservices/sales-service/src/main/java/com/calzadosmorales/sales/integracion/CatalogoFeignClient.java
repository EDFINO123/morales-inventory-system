package com.calzadosmorales.sales.integracion;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.calzadosmorales.sales.integracion.dto.VarianteResumen;

@FeignClient(name = "catalogo-service", url = "${catalog.url}")
public interface CatalogoFeignClient {

    @GetMapping("/api/stock/consultar/{idProducto}/{idTalla}")
    VarianteResumen consultarVariante(@PathVariable("idProducto") Integer idProducto,
            @PathVariable("idTalla") Integer idTalla);

    @PostMapping("/api/stock/descontar")
    void descontarStock(@RequestBody Map<String, Object> cuerpo);

    @PostMapping("/api/stock/reponer")
    void reponerStock(@RequestBody Map<String, Object> cuerpo);
}