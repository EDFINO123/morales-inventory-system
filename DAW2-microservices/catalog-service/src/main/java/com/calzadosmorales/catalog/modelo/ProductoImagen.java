package com.calzadosmorales.catalog.modelo;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "producto_imagen")
@Data
public class ProductoImagen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_imagen")
    private int idImagen;

    @Column(name = "imagen_url", nullable = false, length = 500)
    private String imagenUrl;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    @JsonBackReference(value = "producto-imagen")
    private Producto producto;

    public ProductoImagen() {
    }

    public ProductoImagen(String imagenUrl, Producto producto) {
        this.imagenUrl = imagenUrl;
        this.producto = producto;
    }
}