package com.calzadosmorales.catalog.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.catalog.modelo.Color;
import com.calzadosmorales.catalog.repositorio.IColorRepositorio;

@RestController
@RequestMapping("/api/colores")
public class ColorApiController {

    @Autowired
    private IColorRepositorio repo;

    @GetMapping
    public ResponseEntity<List<Color>> listar() {
        return ResponseEntity.ok(repo.findAll());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Color color) {
        if (repo.findByNombre(color.getNombre()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe un color con ese nombre.");
        }
        color.setId_color(null);
        color.setEstado(true);
        if (color.getCodigoHex() == null || color.getCodigoHex().isEmpty()) {
            color.setCodigoHex("#2563eb");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(color));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Color color) {
        return repo.findById(id)
                .map(existente -> {
                    Color duplicado = repo.findByNombre(color.getNombre());
                    if (duplicado != null && !duplicado.getId_color().equals(id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body("Ese nombre ya pertenece a otro color.");
                    }
                    existente.setNombre(color.getNombre());
                    if (color.getCodigoHex() != null) {
                        existente.setCodigoHex(color.getCodigoHex());
                    }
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