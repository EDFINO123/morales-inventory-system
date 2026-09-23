package com.calzadosmorales.modelo;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "materiales")
@Data
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_material;

    
    @Column(name = "tipo", nullable = false, unique = true)
    private String nombre; 

    @Column(nullable = false)
    private Boolean estado;

    public Material() {
    }

    public Material(Integer id_material, String nombre, Boolean estado) {
        this.id_material = id_material;
        this.nombre = nombre;
        this.estado = estado;
    }

}