package com.ucenfotec.biblioteca.controller;

import com.ucenfotec.biblioteca.dto.StockRequest;
import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/libros")
public class LibroController {

    private final LibroService libroService;

    // Inyección de dependencias por constructor
    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    /**
     * GET /api/v1/libros
     * Lista todos los libros.
     */
    @GetMapping
    public ResponseEntity<List<Libro>> listarTodos() {
        return ResponseEntity.ok(libroService.listarLibros());
    }

    /**
     * GET /api/v1/libros/{id}
     * Obtiene un libro por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Libro> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.obtenerLibroPorId(id));
    }

    /**
     * GET /api/v1/libros/buscar?titulo=xxx
     * Busca libros por título (parcial, ignorando mayúsculas).
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Libro>> buscarPorTitulo(@RequestParam String titulo) {
        return ResponseEntity.ok(libroService.buscarLibroPorTitulo(titulo));
    }

    /**
     * POST /api/v1/libros
     * Crea un nuevo libro.
     */
    @PostMapping
    public ResponseEntity<Libro> crear(@RequestBody Libro libro) {
        Libro nuevoLibro = libroService.crearLibro(libro);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoLibro);
    }

    /**
     * PUT /api/v1/libros/{id}
     * Actualiza todos los campos de un libro.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Libro> actualizar(@PathVariable Long id, @RequestBody Libro libro) {
        return ResponseEntity.ok(libroService.actualizarLibro(id, libro));
    }

    /**
     * PATCH /api/v1/libros/{id}/stock
     * Actualiza únicamente la cantidad disponible de un libro.
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Libro> actualizarStock(@PathVariable Long id,
                                                  @RequestBody StockRequest stockRequest) {
        return ResponseEntity.ok(libroService.actualizarStockLibros(id, stockRequest));
    }
}
