package com.ucenfotec.biblioteca.controller;

import com.ucenfotec.biblioteca.dto.PrestamoRequest;
import com.ucenfotec.biblioteca.entity.Prestamo;
import com.ucenfotec.biblioteca.service.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    /**
     * GET /api/v1/prestamos/usuario/{cedula}
     * Lista los préstamos activos de un usuario por su cédula.
     */
    @GetMapping("/usuario/{cedula}")
    public ResponseEntity<List<Prestamo>> listarActivosPorCedula(@PathVariable String cedula) {
        return ResponseEntity.ok(prestamoService.listarPrestamosActivosPorCedula(cedula));
    }

    /**
     * POST /api/v1/prestamos
     * Registra un nuevo préstamo.
     */
    @PostMapping
    public ResponseEntity<Prestamo> registrarPrestamo(@RequestBody PrestamoRequest request) {
        Prestamo prestamo = prestamoService.registrarPrestamo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamo);
    }

    /**
     * PATCH /api/v1/prestamos/{id}/devolver
     * Registra la devolución de un préstamo.
     */
    @PatchMapping("/{id}/devolver")
    public ResponseEntity<Prestamo> devolverPrestamo(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.devolverPrestamo(id));
    }
}
