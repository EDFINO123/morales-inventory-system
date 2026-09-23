package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venta")
@Data
public class Venta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_venta;

	@Column(nullable = false)
	private LocalDateTime fecha;

	@Column(nullable = false)
	private BigDecimal total;

	@Column(length = 20)
	private String estado;

	@Column(name = "tipo_comprobante", length = 20)
	private String tipoComprobante;

	@Column(length = 5)
	private String serie;

	@Column(length = 20)
	private String numero;
	
	@Column(name = "metodo_pago", length = 20)
	private String metodoPago;


	@Column(length = 20)
	private String origen;


	@Column(name = "codigo_sincronizacion", unique = true, length = 100)
	private String codigoSincronizacion;

	@ManyToOne
	@JoinColumn(name = "id_usuario", nullable = false)
	private Usuario usuario;
    
	@ManyToOne
	@JoinColumn(name = "id_cliente", nullable = false)
	private Cliente cliente;
	
	@OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<DetalleVenta> detalles = new ArrayList<>();

	public Venta() {
	    this.fecha = LocalDateTime.now();
	    this.detalles = new ArrayList<>();
	    this.estado = "REGISTRADA";
	    this.tipoComprobante = "Boleta";
	    this.serie = "B001";
	    this.metodoPago = "Efectivo";
	    this.origen = "WEB"; 
	}

	public void agregarDetalle(DetalleVenta detalle) {
		detalles.add(detalle);
		detalle.setVenta(this);
	}

}