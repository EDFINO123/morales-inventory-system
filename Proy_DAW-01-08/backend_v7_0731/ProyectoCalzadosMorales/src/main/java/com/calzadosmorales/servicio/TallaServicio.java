package com.calzadosmorales.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.calzadosmorales.modelo.Talla;
import com.calzadosmorales.repositorio.ITallaRepositorio;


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