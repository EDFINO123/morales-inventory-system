package com.calzadosmorales.catalog.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.catalog.modelo.Material;
import com.calzadosmorales.catalog.repositorio.IMaterialRepositorio;

@Service
public class MaterialServicio {

    @Autowired
    private IMaterialRepositorio repo;

    public List<Material> listarTodos() {
        return repo.findAll();
    }

    public void guardar(Material material) {
        repo.save(material);
    }

    public Material buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }
}