package com.calzadosmorales.apiREST;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.calzadosmorales.modelo.Rol;
import com.calzadosmorales.modelo.Usuario;
import com.calzadosmorales.repositorio.IRolRepositorio;
import com.calzadosmorales.repositorio.IUsuarioRepositorio;
import com.calzadosmorales.servicio.UsuarioServicio;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioApiController {

    @Autowired
    private IUsuarioRepositorio usuarioRepo;

    @Autowired
    private IRolRepositorio rolRepo; 

    @Autowired
    private UsuarioServicio usuarioServicio;

    @Autowired
    private PasswordEncoder encoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginReq) {
        System.out.println("🔍 Intentando loguear usuario: " + loginReq.getUsuario());
        
        Usuario u = usuarioRepo.findByUsuario(loginReq.getUsuario());
        
        if (u != null) {
            boolean coincide = encoder.matches(loginReq.getClave(), u.getClave());
            System.out.println("🔑 ¿Coinciden las claves con BCrypt?: " + coincide);
            
            if (coincide) {
                if (!u.getEstado()) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("message", "El usuario está desactivado"));
                }
                
                Map<String, Object> respuesta = new HashMap<>();
                respuesta.put("id_usuario", u.getId_usuario());
                respuesta.put("nombre", u.getNombre());
                respuesta.put("usuario", u.getUsuario());
                respuesta.put("rol", u.getRol() != null ? u.getRol().getNombre() : null);
                return ResponseEntity.ok(respuesta);
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Usuario o clave incorrectos"));
    }

  
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listar() {
        List<Map<String, Object>> lista = usuarioServicio.listarUsuarios().stream()
                .map(this::sinClave)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        Usuario u = usuarioServicio.buscarUsuarioPorId(id);
        return u != null ? ResponseEntity.ok(sinClave(u)) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Usuario usuario) {
        if (usuarioRepo.findByUsuario(usuario.getUsuario()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Ese nombre de usuario ya existe."));
        }
        usuario.setId_usuario(null);
        usuario.setEstado(true);
        
      
        if (usuario.getClave() != null && !usuario.getClave().isBlank()) {
            usuario.setClave(encoder.encode(usuario.getClave()));
        }

       
        if (usuario.getRol() != null && usuario.getRol().getId_rol() != null) {
            Rol rolBD = rolRepo.findById(usuario.getRol().getId_rol()).orElse(null);
            usuario.setRol(rolBD);
        }
        
        usuarioRepo.save(usuario); 
        return ResponseEntity.status(HttpStatus.CREATED).body(sinClave(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Usuario usuario) {
        Usuario existente = usuarioServicio.buscarUsuarioPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();

        existente.setNombre(usuario.getNombre());
        existente.setUsuario(usuario.getUsuario());

        if (usuario.getRol() != null && usuario.getRol().getId_rol() != null) {
            Rol rolBD = rolRepo.findById(usuario.getRol().getId_rol()).orElse(null);
            existente.setRol(rolBD);
        }

       
        if (usuario.getClave() != null && !usuario.getClave().isBlank()) {
            String claveIngresada = usuario.getClave();
            if (!claveIngresada.startsWith("$2a$")) {
                existente.setClave(encoder.encode(claveIngresada));
            } else {
                existente.setClave(claveIngresada);
            }
        }

        usuarioRepo.save(existente);
        return ResponseEntity.ok(sinClave(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id) {
        Usuario u = usuarioServicio.buscarUsuarioPorId(id);
        if (u == null) return ResponseEntity.notFound().build();
        u.setEstado(!u.getEstado());
        usuarioRepo.save(u);
        return ResponseEntity.ok(sinClave(u));
    }

    private Map<String, Object> sinClave(Usuario u) {
        Map<String, Object> map = new HashMap<>();
        map.put("id_usuario", u.getId_usuario());
        map.put("nombre", u.getNombre());
        map.put("usuario", u.getUsuario());
        map.put("estado", u.getEstado());
        map.put("rol", u.getRol());
        return map;
    }
}