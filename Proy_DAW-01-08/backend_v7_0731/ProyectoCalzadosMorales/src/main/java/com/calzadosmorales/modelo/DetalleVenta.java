package com.calzadosmorales.modelo;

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
	
	@ManyToOne
	@JoinColumns({
		@JoinColumn(name = "id_producto", referencedColumnName = "id_producto", nullable = false),
		@JoinColumn(name = "id_talla", referencedColumnName = "id_talla", nullable = false)
	})
	private ProductoTalla productoTalla;

	@Column(nullable = false)
	private Integer cantidad;

	@Column(name = "precio", nullable = false)
	private BigDecimal precio;

	@Column(nullable = false)
	private BigDecimal subtotal;

	public DetalleVenta() {
	}

}