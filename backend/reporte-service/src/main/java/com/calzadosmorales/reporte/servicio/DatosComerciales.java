package com.calzadosmorales.reporte.servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.calzadosmorales.reporte.integracion.CatalogoFeignClient;
import com.calzadosmorales.reporte.integracion.SalesFeignClient;
import com.calzadosmorales.reporte.integracion.UsuarioFeignClient;
import com.calzadosmorales.reporte.integracion.dto.ProductoResumen;

@Component
public class DatosComerciales {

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

	public List<ProductoResumen> consultarProductos() {
		return catalogoFeign.listarProductos();
	}

	public List<Map<String, Object>> consultarUsuarios() {
		return usuarioFeign.listarUsuarios();
	}

	private String fecha(LocalDate f) {
		return f == null ? "" : f.toString();
	}
}