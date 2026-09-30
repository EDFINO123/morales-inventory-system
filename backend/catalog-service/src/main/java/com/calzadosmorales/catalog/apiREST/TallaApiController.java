package com.calzadosmorales.catalog.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.catalog.modelo.Talla;
import com.calzadosmorales.catalog.repositorio.ITallaRepositorio;

@RestController
@RequestMapping("/api/tallas")
public class TallaApiController {

    @Autowired
    private ITallaRepositorio repo;

    @GetMapping
    public ResponseEntity<List<Talla>> listar() {
        return ResponseEntity.ok(repo.findAll());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Talla talla) {
        if (repo.findByNombre(talla.getNombre()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe una talla con ese nombre.");
        }
        talla.setId_talla(null);
        talla.setEstado(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(talla));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Talla talla) {
        return repo.findById(id)
                .map(existente -> {
                    Talla duplicada = repo.findByNombre(talla.getNombre());
                    if (duplicada != null && !duplicada.getId_talla().equals(id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body("Ese nombre ya pertenece a otra talla.");
                    }
                    existente.setNombre(talla.getNombre());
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