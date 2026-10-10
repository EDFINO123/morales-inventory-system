package com.calzadosmorales.reporte.apiREST;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.calzadosmorales.reporte.servicio.ReporteServicio;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

	@Autowired
	private ReporteServicio reporteServicio;

	@GetMapping("/json/ventas")
	public ResponseEntity<List<List<Object>>> ventas(
			@RequestParam(required = false) String inicio, @RequestParam(required = false) String fin) {
		return ResponseEntity.ok(reporteServicio.reporteVentas(fecha(inicio), fecha(fin)));
	}

	@GetMapping("/json/stock-valorizado")
	public ResponseEntity<List<List<Object>>> stockValorizado() {
		return ResponseEntity.ok(reporteServicio.stockValorizado());
	}

	@GetMapping("/json/rendimiento-vendedores")
	public ResponseEntity<List<List<Object>>> rendimientoVendedores() {
		return ResponseEntity.ok(reporteServicio.rendimientoVendedores());
	}

	@GetMapping("/json/clientes-frecuentes")
	public ResponseEntity<List<List<Object>>> clientesFrecuentes() {
		return ResponseEntity.ok(reporteServicio.clientesFrecuentes());
	}

	@GetMapping("/json/rotacion-productos")
	public ResponseEntity<List<List<Object>>> rotacionProductos() {
		return ResponseEntity.ok(reporteServicio.rotacionProductos());
	}

	private LocalDate fecha(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(valor);
		} catch (Exception e) {
			return null;
		}
	}
}