package com.calzadosmorales.auth.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.auth.modelo.Rol;
import com.calzadosmorales.auth.repositorio.IRolRepositorio;

@RestController
@RequestMapping("/api/roles")
public class RolApiController {

    @Autowired
    private IRolRepositorio repo;

    @GetMapping
    public ResponseEntity<List<Rol>> listar() {
        return ResponseEntity.ok(repo.findAll());
    }
}