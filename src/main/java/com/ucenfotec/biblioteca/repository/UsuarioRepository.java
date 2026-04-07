package com.ucenfotec.biblioteca.repository;

import com.ucenfotec.biblioteca.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Buscar un usuario por su cédula
    Optional<Usuario> findByCedula(String cedula);

    // Verificar si existe un usuario con esa cédula
    boolean existsByCedula(String cedula);
}
