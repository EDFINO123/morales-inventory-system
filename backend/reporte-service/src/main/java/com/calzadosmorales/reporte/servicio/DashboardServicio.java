package com.calzadosmorales.reporte.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.reporte.integracion.dto.ProductoResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.ProductoTallaResumen;
import com.calzadosmorales.reporte.servicio.VentasAgregacion.AcumVendedor;
import com.calzadosmorales.reporte.util.Mapas;

@Service
public class DashboardServicio {

	@Autowired
	private DatosComerciales datos;

	@Autowired
	private VentasAgregacion ventasAgregacion;

	private static final DateTimeFormatter DIA_SEMANA = DateTimeFormatter.ofPattern("EEE", new Locale("es", "PE"));

	public Map<String, Object> dashAdmin() {
		LocalDate hoy = LocalDate.now();
		List<Map<String, Object>> ventasHoy = datos.consultarVentas(hoy, hoy);

		double ingresosDia = 0;
		int cantidadVentas = 0;
		for (Map<String, Object> venta : ventasHoy) {
			if (esRegistrada(venta)) {
				ingresosDia += Mapas.dbl(venta, "total");
				cantidadVentas++;
			}
		}

		int clientesNuevos = 0;
		YearMonth mesActual = YearMonth.now();
		for (Map<String, Object> cliente : datos.consultarClientes()) {
			LocalDate fechaRegistro = aFecha(cliente.get("fecha_registro"));
			if (fechaRegistro != null && YearMonth.from(fechaRegistro).equals(mesActual)) {
				clientesNuevos++;
			}
		}

		List<ProductoResumen> productos = datos.consultarProductos();
		int productosEnAlerta = 0;
		for (ProductoResumen p : productos) {
			if (!Boolean.TRUE.equals(p.getEstado()) || p.getTallas() == null) {
				continue;
			}
			for (ProductoTallaResumen t : p.getTallas()) {
				if (t.getStock() != null && t.getStock() <= 3) {
					productosEnAlerta++;
				}
			}
		}

		List<Map<String, Object>> ventasTotales = datos.consultarVentas(null, null);
		double ingresosTotales = 0;
		int ventasTotalesCount = 0;
		for (Map<String, Object> venta : ventasTotales) {
			if (esRegistrada(venta)) {
				ingresosTotales += Mapas.dbl(venta, "total");
				ventasTotalesCount++;
			}
		}
		double ticketPromedio = ventasTotalesCount > 0 ? redondear(ingresosTotales / ventasTotalesCount) : 0;

		// Tendencia de ventas de los últimos 7 días.
		List<List<Object>> ventasSemanales = new ArrayList<>();
		for (int i = 6; i >= 0; i--) {
			LocalDate dia = hoy.minusDays(i);
			double suma = 0;
			for (Map<String, Object> venta : ventasTotales) {
				if (!esRegistrada(venta)) {
					continue;
				}
				LocalDate fechaVenta = aFecha(venta.get("fecha"));
				if (dia.equals(fechaVenta)) {
					suma += Mapas.dbl(venta, "total");
				}
			}
			ventasSemanales.add(List.of(dia.format(DIA_SEMANA), redondear(suma)));
		}

		// Stock total por categoría (productos activos).
		Map<String, Double> stockPorCategoria = new LinkedHashMap<>();
		for (ProductoResumen p : productos) {
			if (!Boolean.TRUE.equals(p.getEstado()) || p.getTallas() == null) {
				continue;
			}
			String categoria = p.getCategoria() != null && p.getCategoria().getNombre() != null
					? p.getCategoria().getNombre() : "General";
			double suma = 0;
			for (ProductoTallaResumen t : p.getTallas()) {
				suma += t.getStock() == null ? 0 : t.getStock();
			}
			stockPorCategoria.merge(categoria, suma, Double::sum);
		}
		List<List<Object>> stockCategorias = new ArrayList<>();
		stockPorCategoria.forEach((cat, total) -> stockCategorias.add(List.of(cat, redondear(total))));

		// Top vendedores del mes.
		LocalDate primeroMes = hoy.withDayOfMonth(1);
		List<AcumVendedor> vendedores = new ArrayList<>(ventasAgregacion.acumularVendedores(
				datos.consultarVentas(primeroMes, hoy)));
		vendedores.sort((a, b) -> Double.compare(b.monto, a.monto));
		List<List<Object>> topVendedores = new ArrayList<>();
		int limite = Math.min(vendedores.size(), 5);
		for (int i = 0; i < limite; i++) {
			AcumVendedor v = vendedores.get(i);
			topVendedores.add(List.of(v.nombre, v.transacciones, redondear(v.monto), v.productos.size()));
		}

		Map<String, Object> dash = new LinkedHashMap<>();
		dash.put("ingresosDia", redondear(ingresosDia));
		dash.put("cantidadVentas", cantidadVentas);
		dash.put("clientesNuevos", clientesNuevos);
		dash.put("productosEnAlerta", productosEnAlerta);
		dash.put("ticketPromedio", ticketPromedio);
		dash.put("ventasSemanales", ventasSemanales);
		dash.put("stockCategorias", stockCategorias);
		dash.put("topVendedores", topVendedores);
		return dash;
	}

	private boolean esRegistrada(Map<String, Object> venta) {
		return "REGISTRADA".equalsIgnoreCase(Mapas.strDef(venta, "estado", ""));
	}

	private LocalDate aFecha(Object valor) {
		if (valor == null) {
			return null;
		}
		try {
			String s = String.valueOf(valor);
			if (s.length() >= 10) {
				return LocalDate.parse(s.substring(0, 10));
			}
		} catch (Exception e) {
			return null;
		}
		return null;
	}

	private double redondear(double valor) {
		return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
	}
}