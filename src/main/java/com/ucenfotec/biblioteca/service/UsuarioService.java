package com.ucenfotec.biblioteca.service;

import com.ucenfotec.biblioteca.dto.RegistroRequest;
import com.ucenfotec.biblioteca.entity.Usuario;
import com.ucenfotec.biblioteca.enums.Rol;
import com.ucenfotec.biblioteca.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }


     // Registrar un nuevo usuario con rol USER por defecto.
     // Si ya existe un usuario con esa cédula, retorna 409 Conflict.

    public Usuario registrar(RegistroRequest request) {
        if (usuarioRepository.existsByCedula(request.getCedula())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con la cédula: " + request.getCedula());
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setCedula(request.getCedula());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(request.getPassword());
        usuario.setRol(Rol.USER);

        return usuarioRepository.save(usuario);
    }

    //Busca un usuario por su cédula.

    public Optional<Usuario> buscarPorCedula(String cedula) {
        return usuarioRepository.findByCedula(cedula);
    }

    // Guarda un usuario directamente ---> usado para crear el admin inicial).
    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
}
