package com.calzadosmorales.reporte.apiREST;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.calzadosmorales.reporte.servicio.ReporteServicio;

@RestController
@RequestMapping("/api/reportes")
public class ReporteExportController {

	private static final MediaType EXCEL = MediaType.parseMediaType(
			"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

	@Autowired
	private ReporteServicio reporteServicio;

	@GetMapping("/excel/ventas")
	public ResponseEntity<byte[]> excelVentas(
			@RequestParam(required = false) String inicio, @RequestParam(required = false) String fin) {
		return excel(reporteServicio.excelVentas(fecha(inicio), fecha(fin)), "Ventas.xlsx");
	}

	@GetMapping("/excel/mis-ventas/{idUsuario}")
	public ResponseEntity<byte[]> excelMisVentas(
			@PathVariable int idUsuario,
			@RequestParam(required = false) String inicio,
			@RequestParam(required = false) String fin,
			@RequestParam(required = false) String tipo,
			@RequestParam(required = false) String buscar) {
		return excel(reporteServicio.excelMisVentas(idUsuario, fecha(inicio), fecha(fin), tipo, buscar),
				"Mis_Ventas_" + nombrePeriodo(inicio, fin) + ".xlsx");
	}

	@GetMapping("/excel/stock-valorizado")
	public ResponseEntity<byte[]> excelStockValorizado() {
		return excel(reporteServicio.excelStockValorizado(), "Reporte_Stock_Valorizado.xlsx");
	}

	@GetMapping("/excel/rendimiento-vendedores")
	public ResponseEntity<byte[]> excelRendimientoVendedores() {
		return excel(reporteServicio.excelRendimientoVendedores(), "Reporte_Rendimiento_Vendedores.xlsx");
	}

	@GetMapping("/excel/clientes-frecuentes")
	public ResponseEntity<byte[]> excelClientesFrecuentes() {
		return excel(reporteServicio.excelClientesFrecuentes(), "Reporte_Clientes_Frecuentes.xlsx");
	}

	@GetMapping("/excel/rotacion-productos")
	public ResponseEntity<byte[]> excelRotacionProductos() {
		return excel(reporteServicio.excelRotacionProductos(), "Reporte_Rotacion_Productos.xlsx");
	}

	@GetMapping("/excel/catalogo")
	public ResponseEntity<byte[]> excelCatalogo(
			@RequestParam(required = false) String ids,
			@RequestParam(required = false) String categoriaId,
			@RequestParam(required = false) String filtro) {
		return excel(reporteServicio.excelCatalogo(ids, categoriaId, filtro), "Catalogo_Productos.xlsx");
	}

	@GetMapping("/pdf/catalogo")
	public ResponseEntity<byte[]> pdfCatalogo(
			@RequestParam(required = false) String ids,
			@RequestParam(required = false) String categoriaId,
			@RequestParam(required = false) String filtro) {
		return archivo(reporteServicio.pdfCatalogo(ids, categoriaId, filtro), MediaType.APPLICATION_PDF,
				"Catalogo_Productos.pdf");
	}

	private ResponseEntity<byte[]> excel(byte[] bytes, String nombreArchivo) {
		return archivo(bytes, EXCEL, nombreArchivo);
	}

	private ResponseEntity<byte[]> archivo(byte[] bytes, MediaType tipo, String nombreArchivo) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(tipo);
		headers.setContentDispositionFormData("attachment", nombreArchivo);
		headers.setContentLength(bytes.length);
		return new ResponseEntity<>(bytes, headers, org.springframework.http.HttpStatus.OK);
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

	private String nombrePeriodo(String inicio, String fin) {
		return (inicio == null ? "x" : inicio) + "_al_" + (fin == null ? "x" : fin);
	}
}