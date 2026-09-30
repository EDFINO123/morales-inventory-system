package com.calzadosmorales.catalog.modelo;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "producto_talla")
public class ProductoTalla {

    @EmbeddedId
    private ProductoTallaKey id = new ProductoTallaKey();

    @ManyToOne
    @MapsId("id_producto")
    @JoinColumn(name = "id_producto")
    @JsonBackReference(value = "producto-talla")
    private Producto producto;

    @ManyToOne
    @MapsId("id_talla")
    @JoinColumn(name = "id_talla")
    private Talla talla;

    @Column(nullable = false)
    private Integer stock;

    public ProductoTalla() {
    }

    public ProductoTallaKey getId() {
        return id;
    }

    public void setId(ProductoTallaKey id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Talla getTalla() {
        return talla;
    }

    public void setTalla(Talla talla) {
        this.talla = talla;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}