package com.calzadosmorales.catalog.modelo;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "productos")
@Data
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id_producto;

	@Column(nullable = false, length = 150)
	private String nombre;

	@Column(length = 500)
	private String descripcion;

	@Column(nullable = false)
	private BigDecimal precio;

	@Column(nullable = false)
	private Boolean estado;

	@ManyToOne
	@JoinColumn(name = "id_categoria", nullable = false)
	private Categoria categoria;

	@ManyToOne
	@JoinColumn(name = "id_color")
	private Color color;

	@ManyToOne
	@JoinColumn(name = "id_material")
	private Material material;

	@OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@JsonManagedReference(value = "producto-imagen")
	private List<ProductoImagen> imagenes;

	@OneToMany(mappedBy = "producto", cascade = {CascadeType.MERGE, CascadeType.REFRESH}, fetch = FetchType.EAGER)
	@JsonManagedReference(value = "producto-talla")
	private List<ProductoTalla> tallas;

	public Producto() {
	}
}