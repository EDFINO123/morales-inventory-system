package com.calzadosmorales.sales.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.calzadosmorales.sales.modelo.PersonaNatural;
import com.calzadosmorales.sales.servicio.ClienteServicio;

@RestController
@RequestMapping("/api/personas-naturales")
public class PersonaNaturalApiController {

    @Autowired
    private ClienteServicio service;

    @GetMapping
    public ResponseEntity<List<PersonaNatural>> listar() {
        return ResponseEntity.ok(service.listarPersonasNaturales());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonaNatural> buscarPorId(@PathVariable Integer id) {
        PersonaNatural p = service.buscarPersonaNaturalPorId(id);
        return p != null ? ResponseEntity.ok(p) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody PersonaNatural persona) {
        String error = validar(persona, null);
        if (error != null) return ResponseEntity.status(HttpStatus.CONFLICT).body(error);

        persona.setId_cliente(null);
        persona.setEstado(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.buscarPersonaNaturalPorId(
                guardarYObtenerId(persona)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody PersonaNatural persona) {
        PersonaNatural existente = service.buscarPersonaNaturalPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();

        String error = validar(persona, id);
        if (error != null) return ResponseEntity.status(HttpStatus.CONFLICT).body(error);

        persona.setId_cliente(id);
        persona.setEstado(existente.getEstado());
        persona.setFecha_registro(existente.getFecha_registro());
        service.guardarPersonaNatural(persona);
        return ResponseEntity.ok(persona);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id) {
        PersonaNatural p = service.buscarPersonaNaturalPorId(id);
        if (p == null) return ResponseEntity.notFound().build();
        p.setEstado(!p.getEstado());
        service.guardarPersonaNatural(p);
        return ResponseEntity.ok(p);
    }

    private String validar(PersonaNatural persona, Integer idActual) {
        PersonaNatural porDni = service.buscarPorDni(persona.getDni());
        if (porDni != null && !porDni.getId_cliente().equals(idActual)) return "El DNI ya existe.";

        var porEmail = service.buscarPorEmail(persona.getEmail());
        if (porEmail != null && !porEmail.getId_cliente().equals(idActual)) return "El email ya está registrado.";

        var porTelefono = service.buscarPorTelefono(persona.getTelefono());
        if (porTelefono != null && !porTelefono.getId_cliente().equals(idActual)) return "El teléfono ya está registrado.";

        return null;
    }

    private Integer guardarYObtenerId(PersonaNatural persona) {
        service.guardarPersonaNatural(persona);
        return persona.getId_cliente();
    }
}