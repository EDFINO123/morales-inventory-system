package com.calzadosmorales.apiREST;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.calzadosmorales.servicio.DashboardAdminServicio;
import com.calzadosmorales.servicio.DashboardVendedorServicio;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    @Autowired
    private DashboardAdminServicio adminService;

    @Autowired
    private DashboardVendedorServicio vendedorService;


    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> obtenerDashboardAdmin() {
        Map<String, Object> datos = adminService.cargarPanelAdministrativo();
        return ResponseEntity.ok(datos);
    }

    @GetMapping("/vendedor/{idUsuario}")
    public ResponseEntity<Map<String, Object>> obtenerDashboardVendedor(@PathVariable int idUsuario) {
        Map<String, Object> datos = vendedorService.obtenerDatosDashboardVendedor(idUsuario);
        return ResponseEntity.ok(datos);
    }
}