package com.calzadosmorales.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import com.calzadosmorales.modelo.DetalleVenta;

public interface IDetalleVentaRepositorio extends JpaRepository<DetalleVenta, Integer> {
}