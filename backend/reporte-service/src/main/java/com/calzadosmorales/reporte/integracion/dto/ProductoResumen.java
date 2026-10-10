package com.calzadosmorales.reporte.integracion.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductoResumen {

	private Integer id_producto;
	private String nombre;
	private String descripcion;
	private BigDecimal precio;
	private Boolean estado;
	private CategoriaResumen categoria;
	private ColorResumen color;
	private MaterialResumen material;
	private List<ProductoImagenResumen> imagenes;
	private List<ProductoTallaResumen> tallas;

	public Integer getId_producto() {
		return id_producto;
	}

	public void setId_producto(Integer id_producto) {
		this.id_producto = id_producto;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	public Boolean getEstado() {
		return estado;
	}

	public void setEstado(Boolean estado) {
		this.estado = estado;
	}

	public CategoriaResumen getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaResumen categoria) {
		this.categoria = categoria;
	}

	public ColorResumen getColor() {
		return color;
	}

	public void setColor(ColorResumen color) {
		this.color = color;
	}

	public MaterialResumen getMaterial() {
		return material;
	}

	public void setMaterial(MaterialResumen material) {
		this.material = material;
	}

	public List<ProductoImagenResumen> getImagenes() {
		return imagenes;
	}

	public void setImagenes(List<ProductoImagenResumen> imagenes) {
		this.imagenes = imagenes;
	}

	public List<ProductoTallaResumen> getTallas() {
		return tallas;
	}

	public void setTallas(List<ProductoTallaResumen> tallas) {
		this.tallas = tallas;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class CategoriaResumen {
		private Integer id_categoria;
		private String nombre;

		public Integer getId_categoria() {
			return id_categoria;
		}

		public void setId_categoria(Integer id_categoria) {
			this.id_categoria = id_categoria;
		}

		public String getNombre() {
			return nombre;
		}

		public void setNombre(String nombre) {
			this.nombre = nombre;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ColorResumen {
		private Integer id_color;
		private String nombre;

		public Integer getId_color() {
			return id_color;
		}

		public void setId_color(Integer id_color) {
			this.id_color = id_color;
		}

		public String getNombre() {
			return nombre;
		}

		public void setNombre(String nombre) {
			this.nombre = nombre;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class MaterialResumen {
		private Integer id_material;
		private String nombre;

		public Integer getId_material() {
			return id_material;
		}

		public void setId_material(Integer id_material) {
			this.id_material = id_material;
		}

		public String getNombre() {
			return nombre;
		}

		public void setNombre(String nombre) {
			this.nombre = nombre;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ProductoImagenResumen {
		private int idImagen;
		private String imagenUrl;

		public int getIdImagen() {
			return idImagen;
		}

		public void setIdImagen(int idImagen) {
			this.idImagen = idImagen;
		}

		public String getImagenUrl() {
			return imagenUrl;
		}

		public void setImagenUrl(String imagenUrl) {
			this.imagenUrl = imagenUrl;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ProductoTallaResumen {
		private TallaResumen talla;
		private Integer stock;

		public TallaResumen getTalla() {
			return talla;
		}

		public void setTalla(TallaResumen talla) {
			this.talla = talla;
		}

		public Integer getStock() {
			return stock;
		}

		public void setStock(Integer stock) {
			this.stock = stock;
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class TallaResumen {
		private Integer id_talla;
		private String nombre;

		public Integer getId_talla() {
			return id_talla;
		}

		public void setId_talla(Integer id_talla) {
			this.id_talla = id_talla;
		}

		public String getNombre() {
			return nombre;
		}

		public void setNombre(String nombre) {
			this.nombre = nombre;
		}
	}
}