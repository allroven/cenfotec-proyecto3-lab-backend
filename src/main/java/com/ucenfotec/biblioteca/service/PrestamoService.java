package com.ucenfotec.biblioteca.service;

import com.ucenfotec.biblioteca.dto.PrestamoRequest;
import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.entity.Prestamo;
import com.ucenfotec.biblioteca.entity.Usuario;
import com.ucenfotec.biblioteca.enums.EstadoPrestamo;
import com.ucenfotec.biblioteca.repository.PrestamoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;

    private final UsuarioService usuarioService;
    private final LibroService libroService;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           UsuarioService usuarioService,
                           LibroService libroService) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioService = usuarioService;
        this.libroService = libroService;
    }

    //Lista los préstamos activos de un usuario por su cédula.

    public List<Prestamo> listarPrestamosActivosPorCedula(String cedula) {
        return prestamoRepository.findByUsuarioCedulaAndEstado(cedula, EstadoPrestamo.ACTIVO);
    }

    /**
     * Tener en cuenta estas reglas:
     * - El usuario y el libro deben existir (404 si no).
     * - El libro debe tener cantidadDisponible > 0 (400 si no).
     * - El usuario no puede tener más de 3 préstamos activos (400 si ya tiene 3).
     * - Al registrar, se decrementa cantidadDisponible del libro.
     */
    public Prestamo registrarPrestamo(PrestamoRequest request) {

        Usuario usuario = usuarioService.buscarPorCedula(request.getCedula())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Usuario no encontrado con cédula: " + request.getCedula()));


        Libro libro = libroService.obtenerLibroPorId(request.getLibroId());


        if (libro.getCantidadDisponible() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El libro no tiene ejemplares disponibles.");
        }

        // Verificar que el usuario no tenga más de 3 préstamos activos
        long prestamosActivos = prestamoRepository.countByUsuarioCedulaAndEstado(
                request.getCedula(), EstadoPrestamo.ACTIVO);
        if (prestamosActivos >= 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El usuario ya tiene 3 préstamos activos. No puede solicitar más.");
        }

        // Decrementar la cantidad disponible del libro
        libro.setCantidadDisponible(libro.getCantidadDisponible() - 1);
        libroService.guardarLibro(libro);

        // Crear el préstamo
        Prestamo prestamo = new Prestamo();
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setEstado(EstadoPrestamo.ACTIVO);
        prestamo.setLibro(libro);
        prestamo.setUsuario(usuario);

        return prestamoRepository.save(prestamo);
    }

    /**
     * Registrar la devolución de un préstamo:
     * - Si el préstamo ya fue devuelto, retorna 400 Bad Request.
     * - Incrementa cantidadDisponible del libro.
     * - Cambia el estado a DEVUELTO y registra fecha de Devolución.
     */

    public Prestamo devolverPrestamo(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Préstamo no encontrado con ID: " + id));

        // Verificar que no haya sido devuelto ya
        if (prestamo.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Este préstamo ya fue devuelto.");
        }

        // Incrementar la cantidad disponible del libro
        Libro libro = prestamo.getLibro();
        libro.setCantidadDisponible(libro.getCantidadDisponible() + 1);
        libroService.guardarLibro(libro);

        // Actualizar el préstamo
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        prestamo.setFechaDevolucion(LocalDate.now());

        return prestamoRepository.save(prestamo);
    }
}
