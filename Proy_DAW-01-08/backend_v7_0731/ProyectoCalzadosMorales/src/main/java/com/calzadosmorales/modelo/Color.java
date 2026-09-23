package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "colores")
@Data
public class Color {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_color;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(name = "codigo_hex", length = 7)
    private String codigoHex;

    @Column(nullable = false)
    private Boolean estado;

    public Color() {
    }

    public Color(Integer id_color, String nombre, String codigoHex, Boolean estado) {
        this.id_color = id_color;
        this.nombre = nombre;
        this.codigoHex = codigoHex;
        this.estado = estado;
    }
}