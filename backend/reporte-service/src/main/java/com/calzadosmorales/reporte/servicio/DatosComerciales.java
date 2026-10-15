package com.calzadosmorales.reporte.servicio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.calzadosmorales.reporte.integracion.CatalogoFeignClient;
import com.calzadosmorales.reporte.integracion.SalesFeignClient;
import com.calzadosmorales.reporte.integracion.UsuarioFeignClient;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Component
public class DatosComerciales {

	private static final Logger log = LoggerFactory.getLogger(DatosComerciales.class);

	/**
	 * Caché en memoria con el último resultado exitoso de catalog-service.
	 * Se usa como fallback cuando el circuito está abierto o la llamada falla.
	 */
	private final AtomicReference<List<ProductoResumen>> cacheProductos = new AtomicReference<>();

	@Autowired
	private SalesFeignClient salesFeign;

	@Autowired
	private CatalogoFeignClient catalogoFeign;

	@Autowired
	private UsuarioFeignClient usuarioFeign;

	public List<Map<String, Object>> consultarVentas(LocalDate inicio, LocalDate fin) {
		return salesFeign.consultarVentas(fecha(inicio), fecha(fin));
	}

	public List<Map<String, Object>> consultarClientes() {
		return salesFeign.listarClientes();
	}

	public List<Map<String, Object>> consultarUsuarios() {
		return usuarioFeign.listarUsuarios();
	}

	/**
	 * Única llamada Feign protegida por Circuit Breaker (reporte-service -> catalog-service).
	 * Instancia "catalog-service". Al responder bien, guarda el resultado en caché.
	 */
	@CircuitBreaker(name = "catalog-service", fallbackMethod = "consultarProductosFallback")
	public List<ProductoResumen> consultarProductos() {
		log.info("[CircuitBreaker] Llamada NORMAL a catalog-service (GET /api/productos)");
		List<ProductoResumen> productos = catalogoFeign.listarProductos();
		List<ProductoResumen> copia = productos == null ? new ArrayList<>() : new ArrayList<>(productos);
		cacheProductos.set(copia);
		log.info("[CircuitBreaker] catalog-service respondió OK ({} productos). Caché actualizada.", copia.size());
		return productos;
	}

	/**
	 * Fallback: se ejecuta cuando catalog-service falla o el circuito está abierto.
	 * Devuelve el último resultado válido de la caché; si no existe, una lista vacía
	 * compatible con el tipo esperado para no romper el dashboard.
	 */
	public List<ProductoResumen> consultarProductosFallback(Throwable causa) {
		List<ProductoResumen> cache = cacheProductos.get();
		if (cache != null && !cache.isEmpty()) {
			log.warn("[CircuitBreaker] FALLBACK de catalog-service (motivo: {}). "
					+ "Devolviendo {} producto(s) desde la CACHÉ.", causa.toString(), cache.size());
			return new ArrayList<>(cache);
		}
		log.warn("[CircuitBreaker] FALLBACK de catalog-service (motivo: {}). "
				+ "No hay caché disponible: devolviendo lista vacía para no romper el dashboard.", causa.toString());
		return Collections.emptyList();
	}

	private String fecha(LocalDate f) {
		return f == null ? "" : f.toString();
	}
}
