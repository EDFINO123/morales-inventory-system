package com.calzadosmorales.notificacion.evento;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class NotificacionVentaEvento {

	private Integer idVenta;
	private String numeroComprobante;
	private Integer idUsuario;
	private String nombreVendedor;
	private String clienteNombre;
	private BigDecimal total;
	private String fecha;

	public NotificacionVentaEvento() {
	}
}