package com.calzadosmorales.sales.integracion.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class VarianteResumen {

	private Integer id_producto;
	private String nombre;
	private BigDecimal precio;
	private Boolean estado;
	private Integer id_talla;
	private String talla;
	private Integer stock;

	public VarianteResumen() {
	}
}