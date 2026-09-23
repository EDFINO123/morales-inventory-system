package com.calzadosmorales.sales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calzadosmorales.sales.modelo.DetalleVenta;

public interface IDetalleVentaRepositorio extends JpaRepository<DetalleVenta, Integer> {
}