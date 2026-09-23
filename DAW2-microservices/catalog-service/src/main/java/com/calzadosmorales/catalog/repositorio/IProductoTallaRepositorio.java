package com.calzadosmorales.catalog.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.catalog.modelo.ProductoTalla;
import com.calzadosmorales.catalog.modelo.ProductoTallaKey;

public interface IProductoTallaRepositorio extends JpaRepository<ProductoTalla, ProductoTallaKey> {

}