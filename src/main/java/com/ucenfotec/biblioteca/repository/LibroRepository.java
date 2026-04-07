package com.ucenfotec.biblioteca.repository;

import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.enums.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Buscar libros por categoría
    List<Libro> findByCategoria(Categoria categoria);

    // Buscar libros cuyo título contenga un texto e ignorando las mayúsculas
    List<Libro> findByTituloContainingIgnoreCase(String titulo);

    // Verificar si ya existe un libro con ese ISBN
    boolean existsByIsbn(String isbn);
}
