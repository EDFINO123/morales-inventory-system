package com.calzadosmorales.reporte.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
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
	private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final double META_MENSUAL = 5000.0;
	private static final double TASA_COMISION = 0.05;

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

		// Cantidad de productos activos (estado == true). Se calcula a partir de la
		// misma lista ya obtenida vía Circuit Breaker + caché, sin llamadas extra.
		int productosActivos = 0;
		for (ProductoResumen p : productos) {
			if (Boolean.TRUE.equals(p.getEstado())) {
				productosActivos++;
			}
		}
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
		dash.put("productosActivos", productosActivos);
		dash.put("ticketPromedio", ticketPromedio);
		dash.put("ventasSemanales", ventasSemanales);
		dash.put("stockCategorias", stockCategorias);
		dash.put("topVendedores", topVendedores);
		return dash;
	}

	public Map<String, Object> dashVendedor(int idUsuario) {
		LocalDate hoy = LocalDate.now();
		YearMonth mesActual = YearMonth.now();

		// Ventas del vendedor (solo REGISTRADAS). No se consulta auth-service para
		// evitar la llamada a /api/usuarios, restringida al administrador.
		List<Map<String, Object>> ventasVendedor = new ArrayList<>();
		for (Map<String, Object> venta : datos.consultarVentas(null, null)) {
			if (!esRegistrada(venta)) {
				continue;
			}
			if (Mapas.ent(venta, "id_usuario") != idUsuario) {
				continue;
			}
			ventasVendedor.add(venta);
		}

		// Categoría por producto (para el desglose por género/categoría).
		Map<Integer, String> categoriaPorProducto = new HashMap<>();
		for (ProductoResumen p : datos.consultarProductos()) {
			if (p.getId_producto() != null) {
				String nombre = p.getCategoria() != null && p.getCategoria().getNombre() != null
						? p.getCategoria().getNombre() : "General";
				categoriaPorProducto.put(p.getId_producto(), nombre);
			}
		}

		double ventasMes = 0;
		double totalVendido = 0;
		int paresVendidos = 0;
		Map<String, Integer> paresPorProducto = new LinkedHashMap<>();
		Map<String, Integer> paresPorCategoria = new LinkedHashMap<>();
		Map<Integer, Double> totalPorCliente = new LinkedHashMap<>();
		Map<Integer, String> nombreCliente = new LinkedHashMap<>();
		Map<Integer, String> documentoCliente = new LinkedHashMap<>();
		Map<Integer, String> telefonoCliente = new LinkedHashMap<>();
		Map<Integer, LocalDateTime> ultimaCompraCliente = new LinkedHashMap<>();

		for (Map<String, Object> venta : ventasVendedor) {
			LocalDate fecha = aFecha(venta.get("fecha"));
			totalVendido += Mapas.dbl(venta, "total");
			boolean esDelMes = fecha != null && YearMonth.from(fecha).equals(mesActual);
			if (esDelMes) {
				ventasMes += Mapas.dbl(venta, "total");
				for (Object detalle : Mapas.lista(venta.get("detalles"))) {
					Map<String, Object> det = Mapas.mapa(detalle);
					int cantidad = Mapas.ent(det, "cantidad");
					paresVendidos += cantidad;
					String nombreProd = Mapas.strDef(det, "nombre_producto", "Producto");
					paresPorProducto.merge(nombreProd, cantidad, Integer::sum);
					String categoria = categoriaPorProducto.getOrDefault(Mapas.ent(det, "id_producto"), "General");
					paresPorCategoria.merge(categoria, cantidad, Integer::sum);
				}
			}

			Map<String, Object> cliente = Mapas.mapa(venta.get("cliente"));
			int idCliente = Mapas.ent(cliente, "id_cliente");
			if (idCliente > 0) {
				totalPorCliente.merge(idCliente, Mapas.dbl(venta, "total"), Double::sum);
				nombreCliente.putIfAbsent(idCliente, Mapas.strDef(cliente, "nombre", "Cliente General"));
				documentoCliente.putIfAbsent(idCliente, Mapas.strDef(cliente, "documento", ""));
				telefonoCliente.putIfAbsent(idCliente, Mapas.strDef(cliente, "telefono", ""));
				LocalDateTime ultima = aFechaHora(venta.get("fecha"));
				if (ultima != null && (ultimaCompraCliente.get(idCliente) == null
						|| ultima.isAfter(ultimaCompraCliente.get(idCliente)))) {
					ultimaCompraCliente.put(idCliente, ultima);
				}
			}
		}

		// Totales acumulados (histórico completo del vendedor).
		int totalVentasCerradas = ventasVendedor.size();

		// Producto estrella del mes.
		String productoStar = "Sin ventas";
		int maxPares = 0;
		for (Map.Entry<String, Integer> e : paresPorProducto.entrySet()) {
			if (e.getValue() > maxPares) {
				maxPares = e.getValue();
				productoStar = e.getKey();
			}
		}

		// Mejor cliente histórico.
		String mejorCliente = "Sin registros";
		double maxCliente = 0;
		for (Map.Entry<Integer, Double> e : totalPorCliente.entrySet()) {
			if (e.getValue() > maxCliente) {
				maxCliente = e.getValue();
				mejorCliente = nombreCliente.getOrDefault(e.getKey(), "Cliente General");
			}
		}

		// Tendencia últimos 7 días + meta diaria.
		List<List<Object>> datosBarras = new ArrayList<>();
		double metaDiaria = redondear(META_MENSUAL / 30.0);
		for (int i = 6; i >= 0; i--) {
			LocalDate dia = hoy.minusDays(i);
			double suma = 0;
			for (Map<String, Object> venta : ventasVendedor) {
				LocalDate fechaVenta = aFecha(venta.get("fecha"));
				if (dia.equals(fechaVenta)) {
					suma += Mapas.dbl(venta, "total");
				}
			}
			datosBarras.add(List.of(dia.format(DIA_SEMANA), redondear(suma), metaDiaria));
		}

		// Top categorías del mes.
		List<Map.Entry<String, Integer>> categoriasOrdenadas = new ArrayList<>(paresPorCategoria.entrySet());
		categoriasOrdenadas.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
		List<List<Object>> categoriasTop = new ArrayList<>();
		for (int i = 0; i < Math.min(categoriasOrdenadas.size(), 5); i++) {
			Map.Entry<String, Integer> e = categoriasOrdenadas.get(i);
			categoriasTop.add(List.of(e.getKey(), e.getValue()));
		}

		// Últimos clientes atendidos (más recientes primero).
		List<Integer> idsClientes = new ArrayList<>(ultimaCompraCliente.keySet());
		idsClientes.sort((a, b) -> {
			LocalDateTime fa = ultimaCompraCliente.get(a);
			LocalDateTime fb = ultimaCompraCliente.get(b);
			if (fa == null && fb == null) {
				return 0;
			}
			if (fa == null) {
				return 1;
			}
			if (fb == null) {
				return -1;
			}
			return fb.compareTo(fa);
		});
		List<List<Object>> ultimasVentasVendedor = new ArrayList<>();
		for (int i = 0; i < Math.min(idsClientes.size(), 5); i++) {
			int idCliente = idsClientes.get(i);
			LocalDateTime ultima = ultimaCompraCliente.get(idCliente);
			ultimasVentasVendedor.add(List.of(
					idCliente,
					nombreCliente.getOrDefault(idCliente, "Cliente General"),
					documentoCliente.getOrDefault(idCliente, ""),
					telefonoCliente.getOrDefault(idCliente, ""),
					ultima != null ? ultima.format(FECHA_CORTA) : ""));
		}

		Map<String, Object> dash = new LinkedHashMap<>();
		dash.put("ventasMes", redondear(ventasMes));
		dash.put("comision", redondear(ventasMes * TASA_COMISION));
		dash.put("paresVendidos", paresVendidos);
		dash.put("productoStar", productoStar);
		dash.put("mejorCliente", mejorCliente);
		dash.put("datosBarras", datosBarras);
		dash.put("categoriasTop", categoriasTop);
		dash.put("ultimasVentasVendedor", ultimasVentasVendedor);
		dash.put("comisionAcumulada", redondear(totalVendido * TASA_COMISION));
		dash.put("totalVentasCerradas", totalVentasCerradas);
		dash.put("totalVendido", redondear(totalVendido));
		return dash;
	}

	private boolean esRegistrada(Map<String, Object> venta) {
		return "REGISTRADA".equalsIgnoreCase(Mapas.strDef(venta, "estado", ""));
	}

	private LocalDateTime aFechaHora(Object valor) {
		if (valor == null) {
			return null;
		}
		try {
			return LocalDateTime.parse(String.valueOf(valor));
		} catch (Exception e) {
			return null;
		}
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