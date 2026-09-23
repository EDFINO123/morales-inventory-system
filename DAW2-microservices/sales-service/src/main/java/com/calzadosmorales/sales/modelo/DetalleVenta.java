package com.calzadosmorales.sales.modelo;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "detalle_venta")
@Data
public class DetalleVenta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_detalle;

	@ManyToOne
	@JoinColumn(name = "id_venta", nullable = false)
	private Venta venta;

	// Rediseno: sin relacion JPA a ProductoTalla (dominio catalog).
	// Se guardan los IDs y, opcionalmente, una copia (snapshot) del nombre y talla.
	@Column(name = "id_producto", nullable = false)
	private Integer idProducto;

	@Column(name = "id_talla")
	private Integer idTalla;

	@Column(name = "nombre_producto", length = 150)
	private String nombreProducto;

	@Column(name = "talla", length = 50)
	private String talla;

	@Column(nullable = false)
	private Integer cantidad;

	@Column(name = "precio", nullable = false)
	private BigDecimal precio;

	@Column(nullable = false)
	private BigDecimal subtotal;

	public DetalleVenta() {
	}
}