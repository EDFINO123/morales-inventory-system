package com.calzadosmorales.catalog.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.catalog.modelo.Color;
import com.calzadosmorales.catalog.repositorio.IColorRepositorio;

@Service
public class ColorServicio {

    @Autowired
    private IColorRepositorio repo;

    public List<Color> listarTodos() {
        return repo.findAll();
    }

    public void guardar(Color color) {
        repo.save(color);
    }

    public Color buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }
}