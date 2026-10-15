package com.calzadosmorales.reporte.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.reporte.integracion.dto.ProductoResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.CategoriaResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.ColorResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.MaterialResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.ProductoTallaResumen;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen.TallaResumen;
import com.calzadosmorales.reporte.servicio.VentasAgregacion.AcumVendedor;
import com.calzadosmorales.reporte.util.Mapas;

@Service
public class ReporteServicio {

	@Autowired
	private DatosComerciales datos;

	@Autowired
	private VentasAgregacion ventasAgregacion;

	@Autowired
	private ExcelServicio excelServicio;

	@Autowired
	private PdfServicio pdfServicio;

	private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
	private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	// ---------------- REPORTE VENTAS ----------------
	public List<List<Object>> reporteVentas(LocalDate inicio, LocalDate fin) {
		List<List<Object>> filas = new ArrayList<>();
		for (Map<String, Object> venta : datos.consultarVentas(inicio, fin)) {
			filas.add(filaVenta(venta));
		}
		return filas;
	}

	public byte[] excelVentas(LocalDate inicio, LocalDate fin) {
		return excelServicio.crearExcel("Ventas", new String[]{"Fecha / Hora", "Vendedor", "Cliente", "Comprobante", "Total (S/)", "Estado"},
				reporteVentas(inicio, fin));
	}

	// ---------------- MIS VENTAS (VENDEDOR) ----------------
	public List<List<Object>> misVentas(int idUsuario, LocalDate inicio, LocalDate fin, String tipo, String buscar) {
		String tipoFiltro = tipo == null ? "" : tipo.trim().toLowerCase();
		String buscarFiltro = buscar == null ? "" : buscar.trim().toLowerCase();

		List<List<Object>> filas = new ArrayList<>();
		for (Map<String, Object> venta : datos.consultarVentas(inicio, fin)) {
			if (Mapas.ent(venta, "id_usuario") != idUsuario) {
				continue;
			}
			if (!tipoFiltro.isEmpty()
					&& !Mapas.strDef(venta, "tipo_comprobante", "").toLowerCase().contains(tipoFiltro)) {
				continue;
			}
			String nombreCliente = Mapas.strDef(Mapas.mapa(venta.get("cliente")), "nombre", "Cliente General");
			if (!buscarFiltro.isEmpty() && !nombreCliente.toLowerCase().contains(buscarFiltro)) {
				continue;
			}
			filas.add(filaVenta(venta));
		}
		return filas;
	}

	public byte[] excelMisVentas(int idUsuario, LocalDate inicio, LocalDate fin, String tipo, String buscar) {
		return excelServicio.crearExcel("Mis Ventas",
				new String[]{"Fecha / Hora", "Vendedor", "Cliente", "Comprobante", "Total (S/)", "Estado"},
				misVentas(idUsuario, inicio, fin, tipo, buscar));
	}

	private List<Object> filaVenta(Map<String, Object> venta) {
		String serie = Mapas.strDef(venta, "serie", "");
		String numero = Mapas.strDef(venta, "numero", "");
		String comprobante = serie.isBlank() ? numero : serie + "-" + numero;
		Map<String, Object> cliente = Mapas.mapa(venta.get("cliente"));
		return List.of(
				fechaHora(venta.get("fecha")),
				Mapas.strDef(venta, "vendedor", ""),
				Mapas.strDef(cliente, "nombre", "Cliente General"),
				comprobante,
				redondear(Mapas.dbl(venta, "total")),
				Mapas.strDef(venta, "estado", "REGISTRADA"));
	}

	// ---------------- STOCK VALORIZADO ----------------
	public List<List<Object>> stockValorizado() {
		List<List<Object>> filas = new ArrayList<>();
		for (ProductoResumen producto : productosActivos()) {
			if (producto.getTallas() == null) {
				continue;
			}
			for (ProductoTallaResumen talla : producto.getTallas()) {
				int stock = talla.getStock() == null ? 0 : talla.getStock();
				double precio = precioDe(producto);
				String indicador = stock <= 0 ? "AGOTADO" : stock <= 3 ? "CRÍTICO" : "DISPONIBLE";

				filas.add(List.of(
						producto.getId_producto() == null ? 0 : producto.getId_producto(),
						texto(producto.getNombre()),
						nombreCategoria(producto),
						nombreColor(producto),
						nombreTalla(talla),
						stock,
						precio,
						redondear(precio * stock),
						indicador));
			}
		}
		return filas;
	}

	public byte[] excelStockValorizado() {
		return excelServicio.crearExcel("Stock Valorizado",
				new String[]{"Código", "Producto", "Categoría", "Color", "Talla", "Stock", "Precio Unit. (S/)", "Valor Total (S/)", "Indicador"},
				stockValorizado());
	}

	// ---------------- RENDIMIENTO VENDEDORES ----------------
	public List<List<Object>> rendimientoVendedores() {
		LocalDate primero = LocalDate.now().withDayOfMonth(1);
		List<AcumVendedor> vendedores = new ArrayList<>(ventasAgregacion.acumularVendedores(
				datos.consultarVentas(primero, LocalDate.now())));
		vendedores.sort((a, b) -> Double.compare(b.monto, a.monto));

		List<List<Object>> filas = new ArrayList<>();
		for (AcumVendedor v : vendedores) {
			filas.add(List.of(
					v.idUsuario,
					v.nombre,
					v.usuario,
					v.transacciones,
					redondear(v.monto),
					redondear(v.monto * 0.05)));
		}
		return filas;
	}

	public byte[] excelRendimientoVendedores() {
		return excelServicio.crearExcel("Rendimiento Vendedores",
				new String[]{"ID", "Vendedor", "Usuario", "Transacciones", "Monto Vendido (S/)", "Comisión (5%)"},
				rendimientoVendedores());
	}

	// ---------------- CLIENTES FRECUENTES ----------------
	public List<List<Object>> clientesFrecuentes() {
		Map<String, ClienteAcum> acum = new LinkedHashMap<>();
		for (Map<String, Object> venta : datos.consultarVentas(null, null)) {
			if (!esRegistrada(venta)) {
				continue;
			}
			Map<String, Object> cliente = Mapas.mapa(venta.get("cliente"));
			int idCliente = Mapas.ent(cliente, "id_cliente");
			String nombre = Mapas.strDef(cliente, "nombre", "Cliente General");
			String documento = Mapas.strDef(cliente, "documento", "");
			String key = idCliente > 0 ? "c" + idCliente : "g" + nombre;

			ClienteAcum c = acum.computeIfAbsent(key, k -> {
				ClienteAcum nuevo = new ClienteAcum();
				nuevo.idCliente = idCliente;
				nuevo.nombre = nombre;
				nuevo.documento = documento;
				return nuevo;
			});
			c.visitas++;
			c.total += Mapas.dbl(venta, "total");
			LocalDateTime fecha = aFechaHora(venta.get("fecha"));
			if (fecha != null && (c.ultimaCompra == null || fecha.isAfter(c.ultimaCompra))) {
				c.ultimaCompra = fecha;
			}
		}

		List<ClienteAcum> lista = new ArrayList<>(acum.values());
		lista.sort((a, b) -> Double.compare(b.total, a.total));

		List<List<Object>> filas = new ArrayList<>();
		for (ClienteAcum c : lista) {
			double promedio = c.visitas > 0 ? redondear(c.total / c.visitas) : 0;
			filas.add(List.of(
					c.idCliente,
					c.nombre,
					c.documento,
					c.visitas,
					redondear(c.total),
					promedio,
					c.ultimaCompra != null ? c.ultimaCompra.format(FECHA) : ""));
		}
		return filas;
	}

	public byte[] excelClientesFrecuentes() {
		return excelServicio.crearExcel("Clientes Frecuentes",
				new String[]{"ID", "Cliente", "Documento", "Visitas", "Total Gastado (S/)", "Consumo Promedio (S/)", "Última Compra"},
				clientesFrecuentes());
	}

	// ---------------- ROTACIÓN DE PRODUCTOS ----------------
	public List<List<Object>> rotacionProductos() {
		Map<Integer, Integer> paresPorProducto = new LinkedHashMap<>();
		for (Map<String, Object> venta : datos.consultarVentas(null, null)) {
			if (!esRegistrada(venta)) {
				continue;
			}
			for (Object detalle : Mapas.lista(venta.get("detalles"))) {
				Map<String, Object> det = Mapas.mapa(detalle);
				int idProducto = Mapas.ent(det, "id_producto");
				if (idProducto > 0) {
					paresPorProducto.merge(idProducto, Mapas.ent(det, "cantidad"), Integer::sum);
				}
			}
		}

		List<List<Object>> filas = new ArrayList<>();
		for (ProductoResumen producto : productosActivos()) {
			int pares = paresPorProducto.getOrDefault(producto.getId_producto(), 0);
			String clasificacion = pares <= 0 ? "FANTASMA" : pares >= 10 ? "ESTRELLA" : "REGULAR";
			filas.add(List.of(
					producto.getId_producto() == null ? 0 : producto.getId_producto(),
					texto(producto.getNombre()),
					nombreCategoria(producto),
					nombreColor(producto),
					precioDe(producto),
					pares,
					clasificacion));
		}
		filas.sort((a, b) -> Integer.compare(entero(b.get(5)), entero(a.get(5))));
		return filas;
	}

	public byte[] excelRotacionProductos() {
		return excelServicio.crearExcel("Rotación Productos",
				new String[]{"ID", "Producto", "Categoría", "Color", "Precio Unit. (S/)", "Pares Vendidos", "Clasificación"},
				rotacionProductos());
	}

	// ---------------- CATÁLOGO (EXCEL / PDF) ----------------
	public List<ProductoResumen> catalogo(String ids, String categoriaId, String filtro) {
		Set<Integer> idsFiltro = parseIds(ids);
		Integer categoriaFiltro = parseId(categoriaId);
		String texto = filtro == null ? "" : filtro.trim().toLowerCase();

		List<ProductoResumen> result = new ArrayList<>();
		for (ProductoResumen producto : datos.consultarProductos()) {
			if (idsFiltro != null && !idsFiltro.contains(producto.getId_producto())) {
				continue;
			}
			if (categoriaFiltro != null && (producto.getCategoria() == null
					|| !categoriaFiltro.equals(producto.getCategoria().getId_categoria()))) {
				continue;
			}
			if (!texto.isEmpty()) {
				String nombre = texto(producto.getNombre()).toLowerCase();
				String categoria = nombreCategoria(producto).toLowerCase();
				String color = nombreColor(producto).toLowerCase();
				if (!nombre.contains(texto) && !categoria.contains(texto) && !color.contains(texto)) {
					continue;
				}
			}
			result.add(producto);
		}
		return result;
	}

	public byte[] excelCatalogo(String ids, String categoriaId, String filtro) {
		List<List<Object>> filas = new ArrayList<>();
		for (ProductoResumen p : catalogo(ids, categoriaId, filtro)) {
			filas.add(List.of(
					p.getId_producto() == null ? 0 : p.getId_producto(),
					texto(p.getNombre()),
					nombreCategoria(p),
					nombreColor(p),
					nombreMaterial(p),
					tallasResumen(p.getTallas()),
					precioDe(p),
					Boolean.TRUE.equals(p.getEstado()) ? "ACTIVO" : "INACTIVO"));
		}
		return excelServicio.crearExcel("Catálogo",
				new String[]{"Código", "Producto", "Categoría", "Color", "Material", "Tallas", "Precio (S/)", "Estado"},
				filas);
	}

	public byte[] pdfCatalogo(String ids, String categoriaId, String filtro) {
		return pdfServicio.generarCatalogo(catalogo(ids, categoriaId, filtro));
	}

	// ---------------- MIS CLIENTES (VENDEDOR) ----------------
	public List<Map<String, Object>> misClientes(int idVendedor) {
		Map<Integer, Map<String, Object>> clientesFull = new LinkedHashMap<>();
		for (Map<String, Object> c : datos.consultarClientes()) {
			int id = Mapas.ent(c, "id_cliente");
			if (id > 0) {
				clientesFull.put(id, c);
			}
		}

		Map<String, ClienteMis> acum = new LinkedHashMap<>();
		for (Map<String, Object> venta : datos.consultarVentas(null, null)) {
			if (!esRegistrada(venta) || Mapas.ent(venta, "id_usuario") != idVendedor) {
				continue;
			}
			Map<String, Object> cliente = Mapas.mapa(venta.get("cliente"));
			int idCliente = Mapas.ent(cliente, "id_cliente");
			String key = idCliente > 0 ? "c" + idCliente
					: "g" + Mapas.strDef(cliente, "nombre", "Cliente General");

			ClienteMis cm = acum.computeIfAbsent(key, k -> {
				ClienteMis nuevo = new ClienteMis();
				nuevo.idCliente = idCliente;
				nuevo.nombre = Mapas.strDef(cliente, "nombre", "Cliente General");
				nuevo.documento = Mapas.strDef(cliente, "documento", "");
				nuevo.telefono = Mapas.strDef(cliente, "telefono", "");
				nuevo.correo = Mapas.strDef(cliente, "email", "");
				return nuevo;
			});
			cm.compras++;
			cm.total += Mapas.dbl(venta, "total");
			LocalDateTime ultima = aFechaHora(venta.get("fecha"));
			if (ultima != null && (cm.ultimaCompra == null || ultima.isAfter(cm.ultimaCompra))) {
				cm.ultimaCompra = ultima;
			}
		}

		List<ClienteMis> lista = new ArrayList<>(acum.values());
		lista.sort((a, b) -> Double.compare(b.total, a.total));

		List<Map<String, Object>> respuesta = new ArrayList<>();
		for (ClienteMis cm : lista) {
			Map<String, Object> full = clientesFull.get(cm.idCliente);
			boolean juridica = full != null && (full.containsKey("ruc") || full.containsKey("razonSocial"));
			String nombre = cm.nombre;
			String apellido = "";
			if (full != null) {
				if (juridica) {
					nombre = Mapas.strDef(full, "razonSocial", cm.nombre);
				} else {
					nombre = Mapas.strDef(full, "nombre", cm.nombre);
					apellido = Mapas.strDef(full, "apellido", "");
				}
			}

			Map<String, Object> fila = new LinkedHashMap<>();
			fila.put("id_cliente", cm.idCliente);
			fila.put("nombre", nombre);
			fila.put("apellido", apellido);
			fila.put("documento", cm.documento);
			fila.put("telefono", cm.telefono);
			fila.put("correo", cm.correo);
			fila.put("fecha_registro", full != null ? Mapas.strDef(full, "fecha_registro", "") : "");
			fila.put("tipo", juridica ? "JURIDICA" : "NATURAL");
			fila.put("totalCompras", cm.compras);
			fila.put("totalGastado", redondear(cm.total));
			fila.put("ultimaCompra", cm.ultimaCompra != null ? cm.ultimaCompra.format(FECHA) : "");
			respuesta.add(fila);
		}
		return respuesta;
	}

	// ---------------- HELPERS ----------------
	private List<ProductoResumen> productosActivos() {
		List<ProductoResumen> activos = new ArrayList<>();
		for (ProductoResumen p : datos.consultarProductos()) {
			if (Boolean.TRUE.equals(p.getEstado())) {
				activos.add(p);
			}
		}
		return activos;
	}

	private boolean esRegistrada(Map<String, Object> venta) {
		return "REGISTRADA".equalsIgnoreCase(Mapas.strDef(venta, "estado", ""));
	}

	private double precioDe(ProductoResumen p) {
		return p.getPrecio() == null ? 0 : p.getPrecio().doubleValue();
	}

	private String texto(String s) {
		return s == null ? "" : s;
	}

	private String nombreCategoria(ProductoResumen p) {
		CategoriaResumen c = p.getCategoria();
		return c != null && c.getNombre() != null ? c.getNombre() : "";
	}

	private String nombreColor(ProductoResumen p) {
		ColorResumen c = p.getColor();
		return c != null && c.getNombre() != null ? c.getNombre() : "";
	}

	private String nombreMaterial(ProductoResumen p) {
		MaterialResumen m = p.getMaterial();
		return m != null && m.getNombre() != null ? m.getNombre() : "";
	}

	private String nombreTalla(ProductoTallaResumen t) {
		TallaResumen talla = t.getTalla();
		return talla != null && talla.getNombre() != null ? talla.getNombre() : "";
	}

	private String tallasResumen(List<ProductoTallaResumen> tallas) {
		if (tallas == null || tallas.isEmpty()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (ProductoTallaResumen t : tallas) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			String nombre = nombreTalla(t);
			sb.append(nombre.isBlank() ? "?" : nombre);
			sb.append(": ").append(t.getStock() == null ? "0" : t.getStock());
		}
		return sb.toString();
	}

	private String fechaHora(Object valor) {
		if (valor == null) {
			return "";
		}
		String s = String.valueOf(valor);
		try {
			return LocalDateTime.parse(s).format(FECHA_HORA);
		} catch (Exception e) {
			// formato alternativo
		}
		try {
			return OffsetDateTime.parse(s).format(FECHA_HORA);
		} catch (Exception e) {
			return s;
		}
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

	private double redondear(double valor) {
		return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
	}

	private int entero(Object o) {
		try {
			return ((Number) o).intValue();
		} catch (Exception e) {
			return 0;
		}
	}

	private Set<Integer> parseIds(String ids) {
		if (ids == null || ids.isBlank()) {
			return null;
		}
		java.util.HashSet<Integer> set = new java.util.HashSet<>();
		for (String parte : ids.split(",")) {
			try {
				set.add(Integer.parseInt(parte.trim()));
			} catch (NumberFormatException e) {
				// ignorar valores no numéricos
			}
		}
		return set.isEmpty() ? null : set;
	}

	private Integer parseId(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static class ClienteAcum {
		int idCliente;
		String nombre = "";
		String documento = "";
		int visitas = 0;
		double total = 0;
		LocalDateTime ultimaCompra;
	}

	private static class ClienteMis {
		int idCliente;
		String nombre = "";
		String documento = "";
		String telefono = "";
		String correo = "";
		int compras = 0;
		double total = 0;
		LocalDateTime ultimaCompra;
	}
}