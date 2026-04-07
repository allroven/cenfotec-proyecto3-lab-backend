package com.ucenfotec.biblioteca.service;

import com.ucenfotec.biblioteca.dto.StockRequest;
import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.enums.Categoria;
import com.ucenfotec.biblioteca.repository.LibroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    //Lista todos los libros.

    public List<Libro> listarLibros() {
        return libroRepository.findAll();
    }

    //Obtiene un libro por su ID.

    public Libro obtenerLibroPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Libro no encontrado con ID: " + id));
    }

    //Busca libros cuyo título contenga el título buscado, ignorando mayúsculas.
    public List<Libro> buscarLibroPorTitulo(String titulo) {
        return libroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    //Busca libros por categoría.
    public List<Libro> buscarLibroPorCategoria(Categoria categoria) {
        return libroRepository.findByCategoria(categoria);
    }

    //Crea un nuevo libro.

    public Libro crearLibro(Libro libro) {
        return libroRepository.save(libro);
    }

    //Actualiza todos los campos de un libro existente.

    public Libro actualizarLibro(Long id, Libro libroActualizado) {
        Libro libro = obtenerLibroPorId(id);
        libro.setTitulo(libroActualizado.getTitulo());
        libro.setAutor(libroActualizado.getAutor());
        libro.setIsbn(libroActualizado.getIsbn());
        libro.setCantidadDisponible(libroActualizado.getCantidadDisponible());
        libro.setCategoria(libroActualizado.getCategoria());
        return libroRepository.save(libro);
    }

    //Actualiza únicamente la cantidad disponible de un libro.

    public Libro actualizarStockLibros(Long id, StockRequest stockRequest) {
        Libro libro = obtenerLibroPorId(id);
        libro.setCantidadDisponible(stockRequest.getCantidadDisponible());
        return libroRepository.save(libro);
    }

    // Guarda un libro (usado internamente para decrementar/incrementar stock).

    public Libro guardarLibro(Libro libro) {
        return libroRepository.save(libro);
    }
}
