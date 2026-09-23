package com.calzadosmorales.catalog.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.catalog.modelo.Categoria;
import com.calzadosmorales.catalog.repositorio.ICategoriaRepositorio;

@Service
public class CategoriaServicio {

    @Autowired
    private ICategoriaRepositorio repo;

    public List<Categoria> listarTodas() {
        return repo.findAll();
    }

    public void guardar(Categoria categoria) {
        repo.save(categoria);
    }
}