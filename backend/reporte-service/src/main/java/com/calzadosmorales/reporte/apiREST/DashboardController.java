package com.calzadosmorales.reporte.apiREST;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.calzadosmorales.reporte.servicio.DashboardServicio;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

	@Autowired
	private DashboardServicio dashboardServicio;

	@GetMapping("/admin")
	public ResponseEntity<Map<String, Object>> dashAdmin() {
		return ResponseEntity.ok(dashboardServicio.dashAdmin());
	}

	@GetMapping("/vendedor/{idUsuario}")
	public ResponseEntity<Map<String, Object>> dashVendedor(@PathVariable int idUsuario) {
		return ResponseEntity.ok(dashboardServicio.dashVendedor(idUsuario));
	}
}