package com.calzadosmorales.auth.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.calzadosmorales.auth.modelo.Rol;
import com.calzadosmorales.auth.modelo.Usuario;
import com.calzadosmorales.auth.repositorio.IRolRepositorio;
import com.calzadosmorales.auth.repositorio.IUsuarioRepositorio;

@Service
public class UsuarioServicio {

    @Autowired
    private IUsuarioRepositorio usuarioRepo;

    @Autowired
    private IRolRepositorio rolRepo;

    @Autowired
    private PasswordEncoder encoder;

    public void guardarUsuario(Usuario usuario) {
        String claveProcesada = encoder.encode(usuario.getClave());
        usuario.setClave(claveProcesada);
        usuarioRepo.save(usuario);
    }

    public boolean validarCredenciales(String usuario, String clave) {
        Usuario u = usuarioRepo.findByUsuario(usuario);
        return u != null && encoder.matches(clave, u.getClave());
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepo.findAll();
    }

    public Usuario buscarUsuarioPorId(Integer id) {
        return usuarioRepo.findById(id).orElse(null);
    }

    public Usuario buscarPorUsuario(String usuario) {
        return usuarioRepo.findByUsuario(usuario);
    }

    public List<Rol> listarRoles() {
        return rolRepo.findAll();
    }
}