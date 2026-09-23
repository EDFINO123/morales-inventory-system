package com.calzadosmorales.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.modelo.Material;
import com.calzadosmorales.repositorio.IMaterialRepositorio;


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
