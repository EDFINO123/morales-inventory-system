package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty; // 🌟 NUEVO IMPORT

@Entity
@Table(name = "producto_talla")
@Data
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

    public ProductoTalla() {}

}