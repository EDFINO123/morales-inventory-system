package com.calzadosmorales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.modelo.ProductoTalla;
import com.calzadosmorales.modelo.ProductoTallaKey;

public interface IProductoTallaRepositorio extends JpaRepository<ProductoTalla, ProductoTallaKey> {
    
}