package com.ucenfotec.biblioteca.repository;

import com.ucenfotec.biblioteca.entity.Prestamo;
import com.ucenfotec.biblioteca.enums.EstadoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    // Obtener todos los préstamos activos de un usuario por cédula
    List<Prestamo> findByUsuarioCedulaAndEstado(String cedula, EstadoPrestamo estado);

    // Obtener todos los préstamos activos de un libro en específico
    List<Prestamo> findByLibroIdAndEstado(Long libroId, EstadoPrestamo estado);

    // Contar préstamos activos de un usuario se tiene que limitar a 3 como maximo
    long countByUsuarioCedulaAndEstado(String cedula, EstadoPrestamo estado);
}
