package com.calzadosmorales.catalog.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.catalog.modelo.Material;
import com.calzadosmorales.catalog.repositorio.IMaterialRepositorio;

@RestController
@RequestMapping("/api/materiales")
public class MaterialApiController {

    @Autowired
    private IMaterialRepositorio repo;

    @GetMapping
    public ResponseEntity<List<Material>> listar() {
        return ResponseEntity.ok(repo.findAll());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Material material) {
        if (repo.findByNombre(material.getNombre()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe un material con ese nombre.");
        }
        material.setId_material(null);
        material.setEstado(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(material));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Material material) {
        return repo.findById(id)
                .map(existente -> {
                    Material duplicado = repo.findByNombre(material.getNombre());
                    if (duplicado != null && !duplicado.getId_material().equals(id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body("Ese nombre ya pertenece a otro material.");
                    }
                    existente.setNombre(material.getNombre());
                    repo.save(existente);
                    return ResponseEntity.ok(existente);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id) {
        return repo.findById(id)
                .map(existente -> {
                    existente.setEstado(!existente.getEstado());
                    repo.save(existente);
                    return ResponseEntity.ok(existente);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}