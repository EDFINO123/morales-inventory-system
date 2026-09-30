package com.calzadosmorales.sales.apiREST;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.calzadosmorales.sales.modelo.PersonaJuridica;
import com.calzadosmorales.sales.servicio.ClienteServicio;

@RestController
@RequestMapping("/api/personas-juridicas")
public class PersonaJuridicaApiController {

    @Autowired
    private ClienteServicio service;

    @GetMapping
    public ResponseEntity<List<PersonaJuridica>> listar() {
        return ResponseEntity.ok(service.listarPersonasJuridicas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonaJuridica> buscarPorId(@PathVariable Integer id) {
        PersonaJuridica p = service.buscarPersonaJuridicaPorId(id);
        return p != null ? ResponseEntity.ok(p) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody PersonaJuridica persona) {
        String error = validar(persona, null);
        if (error != null) return ResponseEntity.status(HttpStatus.CONFLICT).body(error);

        persona.setId_cliente(null);
        persona.setEstado(true);
        service.guardarPersonaJuridica(persona);
        return ResponseEntity.status(HttpStatus.CREATED).body(persona);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody PersonaJuridica persona) {
        PersonaJuridica existente = service.buscarPersonaJuridicaPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();

        String error = validar(persona, id);
        if (error != null) return ResponseEntity.status(HttpStatus.CONFLICT).body(error);

        persona.setId_cliente(id);
        persona.setEstado(existente.getEstado());
        persona.setFecha_registro(existente.getFecha_registro());
        service.guardarPersonaJuridica(persona);
        return ResponseEntity.ok(persona);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id) {
        PersonaJuridica p = service.buscarPersonaJuridicaPorId(id);
        if (p == null) return ResponseEntity.notFound().build();
        p.setEstado(!p.getEstado());
        service.guardarPersonaJuridica(p);
        return ResponseEntity.ok(p);
    }

    private String validar(PersonaJuridica persona, Integer idActual) {
        PersonaJuridica porRuc = service.buscarPorRuc(persona.getRuc());
        if (porRuc != null && !porRuc.getId_cliente().equals(idActual)) return "El RUC ya existe.";

        PersonaJuridica porRazon = service.buscarPorRazonSocial(persona.getRazonSocial());
        if (porRazon != null && !porRazon.getId_cliente().equals(idActual)) return "La razón social ya existe.";

        var porEmail = service.buscarPorEmail(persona.getEmail());
        if (porEmail != null && !porEmail.getId_cliente().equals(idActual)) return "El email ya está registrado.";

        var porTelefono = service.buscarPorTelefono(persona.getTelefono());
        if (porTelefono != null && !porTelefono.getId_cliente().equals(idActual)) return "El teléfono ya está registrado.";

        return null;
    }
}