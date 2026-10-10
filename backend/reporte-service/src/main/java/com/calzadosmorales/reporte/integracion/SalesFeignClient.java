package com.calzadosmorales.reporte.integracion;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "sales-service")
public interface SalesFeignClient {

    @GetMapping("/api/ventas/consulta")
    List<Map<String, Object>> consultarVentas(@RequestParam("inicio") String inicio, @RequestParam("fin") String fin);

    @GetMapping("/api/clientes")
    List<Map<String, Object>> listarClientes();
}