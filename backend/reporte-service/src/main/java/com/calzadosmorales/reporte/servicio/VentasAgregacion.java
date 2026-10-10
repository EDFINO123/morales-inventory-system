package com.calzadosmorales.reporte.servicio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.calzadosmorales.reporte.util.Mapas;

/**
 * Agrega las ventas por vendedor resolviendo el nombre/usuario contra auth-service.
 * Solo considera ventas en estado REGISTRADA (excluye ANULADO).
 */
@Component
public class VentasAgregacion {

	@Autowired
	private DatosComerciales datos;

	public static class AcumVendedor {
		public final String nombre;
		public final String usuario;
		public int idUsuario = 0;
		public int transacciones = 0;
		public double monto = 0;
		public final Set<Integer> productos = new HashSet<>();

		public AcumVendedor(String nombre, String usuario) {
			this.nombre = nombre;
			this.usuario = usuario == null ? "" : usuario;
		}
	}

	public List<AcumVendedor> acumularVendedores(List<Map<String, Object>> ventas) {
		Map<Integer, Map<String, Object>> usuarioPorId = usuarioPorId();
		Set<Integer> idsVendedor = idsVendedores(usuarioPorId);

		Map<String, AcumVendedor> acum = new LinkedHashMap<>();

		for (Map<String, Object> venta : ventas) {
			if (!"REGISTRADA".equalsIgnoreCase(Mapas.strDef(venta, "estado", ""))) {
				continue;
			}
			int idUsuario = Mapas.ent(venta, "id_usuario");
			Map<String, Object> usuario = idUsuario > 0 ? usuarioPorId.get(idUsuario) : null;

			String key;
			AcumVendedor acumulado;
			if (usuario != null) {
				key = "u" + idUsuario;
				acumulado = acum.computeIfAbsent(key, k -> new AcumVendedor(
						Mapas.strDef(usuario, "nombre", ""), Mapas.strDef(usuario, "usuario", "")));
				acumulado.idUsuario = idUsuario;
				idsVendedor.add(idUsuario);
			} else {
				String nombreVend = Mapas.strDef(venta, "vendedor", "Sin asignar");
				key = "s" + nombreVend;
				acumulado = acum.computeIfAbsent(key, k -> new AcumVendedor(nombreVend, ""));
			}

			acumulado.transacciones++;
			acumulado.monto += Mapas.dbl(venta, "total");
			for (Object detalle : Mapas.lista(venta.get("detalles"))) {
				acumulado.productos.add(Mapas.ent(Mapas.mapa(detalle), "id_producto"));
			}
		}

		// Vendedores activos sin ventas en el periodo: aparecen con cero.
		for (int idUsuario : idsVendedor) {
			String key = "u" + idUsuario;
			Map<String, Object> usuario = usuarioPorId.get(idUsuario);
			if (usuario != null) {
				AcumVendedor nuevo = acum.computeIfAbsent(key, k -> new AcumVendedor(
						Mapas.strDef(usuario, "nombre", ""), Mapas.strDef(usuario, "usuario", "")));
				nuevo.idUsuario = idUsuario;
			}
		}

		return new ArrayList<>(acum.values());
	}

	private Map<Integer, Map<String, Object>> usuarioPorId() {
		Map<Integer, Map<String, Object>> mapa = new HashMap<>();
		for (Map<String, Object> u : datos.consultarUsuarios()) {
			int id = Mapas.ent(u, "id_usuario");
			if (id > 0) {
				mapa.put(id, u);
			}
		}
		return mapa;
	}

	private Set<Integer> idsVendedores(Map<Integer, Map<String, Object>> usuarioPorId) {
		Set<Integer> ids = new HashSet<>();
		for (Map.Entry<Integer, Map<String, Object>> e : usuarioPorId.entrySet()) {
			String rol = Mapas.strDef(Mapas.mapa(e.getValue().get("rol")), "nombre", "");
			if ("VENDEDOR".equalsIgnoreCase(rol)) {
				ids.add(e.getKey());
			}
		}
		return ids;
	}
}