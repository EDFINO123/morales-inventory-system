package com.calzadosmorales.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.calzadosmorales.modelo.Categoria;
import com.calzadosmorales.repositorio.ICategoriaRepositorio;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaApiController {

    @Autowired
    private ICategoriaRepositorio categoriaRepository;

    @GetMapping
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Categoria categoria) {
        if (categoriaRepository.findByNombre(categoria.getNombre()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe una categoría con ese nombre.");
        }
        categoria.setId_categoria(null);
        categoria.setEstado(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaRepository.save(categoria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody Categoria categoria) {
        return categoriaRepository.findById(id)
                .map(existente -> {
                    Categoria duplicada = categoriaRepository.findByNombre(categoria.getNombre());
                    if (duplicada != null && !duplicada.getId_categoria().equals(id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body("Ese nombre ya pertenece a otra categoría.");
                    }
                    existente.setNombre(categoria.getNombre());
                    categoriaRepository.save(existente);
                    return ResponseEntity.ok(existente);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        return categoriaRepository.findById(id)
                .map(existente -> {
                   
                    existente.setEstado(!existente.getEstado());
                    categoriaRepository.save(existente);
                    return ResponseEntity.ok(existente);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    
    
}