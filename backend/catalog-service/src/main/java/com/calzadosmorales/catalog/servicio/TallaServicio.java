package com.calzadosmorales.catalog.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.catalog.modelo.Talla;
import com.calzadosmorales.catalog.repositorio.ITallaRepositorio;

@Service
public class TallaServicio {

    @Autowired
    private ITallaRepositorio repo;

    public List<Talla> listarTodas() {
        return repo.findAll();
    }

    public void guardar(Talla talla) {
        repo.save(talla);
    }

    public Talla buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }
}