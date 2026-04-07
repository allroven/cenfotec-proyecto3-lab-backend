package com.ucenfotec.biblioteca.service;

import com.ucenfotec.biblioteca.dto.PrestamoRequest;
import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.entity.Prestamo;
import com.ucenfotec.biblioteca.entity.Usuario;
import com.ucenfotec.biblioteca.enums.Categoria;
import com.ucenfotec.biblioteca.enums.EstadoPrestamo;
import com.ucenfotec.biblioteca.enums.Rol;
import com.ucenfotec.biblioteca.repository.PrestamoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceTest {

    @Mock
    private PrestamoRepository prestamoRepository;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private LibroService libroService;

    @InjectMocks
    private PrestamoService prestamoService;

    private Usuario usuario;
    private Libro libro;
    private PrestamoRequest request;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCedula("112233445");
        usuario.setNombre("Juan");
        usuario.setRol(Rol.USER);

        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("Clean Code");
        libro.setIsbn("978-0132350884");
        libro.setCantidadDisponible(5);
        libro.setCategoria(Categoria.TECNOLOGIA);

        request = new PrestamoRequest("112233445", 1L);
    }

    // ── Reglas POST /prestamos ──────────────────────────────────────────────

    @Test
    void registrarPrestamo_lanza404_siUsuarioNoExiste() {
        when(usuarioService.buscarPorCedula("112233445")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> prestamoService.registrarPrestamo(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void registrarPrestamo_lanza404_siLibroNoExiste() {
        when(usuarioService.buscarPorCedula("112233445")).thenReturn(Optional.of(usuario));
        when(libroService.obtenerLibroPorId(1L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> prestamoService.registrarPrestamo(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void registrarPrestamo_lanza400_siStockEsCero() {
        libro.setCantidadDisponible(0);
        when(usuarioService.buscarPorCedula("112233445")).thenReturn(Optional.of(usuario));
        when(libroService.obtenerLibroPorId(1L)).thenReturn(libro);

        assertThatThrownBy(() -> prestamoService.registrarPrestamo(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void registrarPrestamo_lanza400_siUsuarioTiene3PrestamosActivos() {
        when(usuarioService.buscarPorCedula("112233445")).thenReturn(Optional.of(usuario));
        when(libroService.obtenerLibroPorId(1L)).thenReturn(libro);
        when(prestamoRepository.countByUsuarioCedulaAndEstado("112233445", EstadoPrestamo.ACTIVO))
                .thenReturn(3L);

        assertThatThrownBy(() -> prestamoService.registrarPrestamo(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void registrarPrestamo_decrementaStockDelLibro() {
        when(usuarioService.buscarPorCedula("112233445")).thenReturn(Optional.of(usuario));
        when(libroService.obtenerLibroPorId(1L)).thenReturn(libro);
        when(prestamoRepository.countByUsuarioCedulaAndEstado("112233445", EstadoPrestamo.ACTIVO))
                .thenReturn(0L);
        when(prestamoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        prestamoService.registrarPrestamo(request);

        verify(libroService).guardarLibro(argThat(l -> l.getCantidadDisponible() == 4));
    }

    @Test
    void registrarPrestamo_creaPrestamoConEstadoACTIVO() {
        when(usuarioService.buscarPorCedula("112233445")).thenReturn(Optional.of(usuario));
        when(libroService.obtenerLibroPorId(1L)).thenReturn(libro);
        when(prestamoRepository.countByUsuarioCedulaAndEstado("112233445", EstadoPrestamo.ACTIVO))
                .thenReturn(1L);
        when(prestamoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Prestamo resultado = prestamoService.registrarPrestamo(request);

        assertThat(resultado.getEstado()).isEqualTo(EstadoPrestamo.ACTIVO);
        assertThat(resultado.getFechaPrestamo()).isEqualTo(LocalDate.now());
        assertThat(resultado.getFechaDevolucion()).isNull();
    }

    // ── Reglas PATCH /prestamos/{id}/devolver ──────────────────────────────

    @Test
    void devolverPrestamo_lanza400_siYaFueDevuelto() {
        Prestamo prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));

        assertThatThrownBy(() -> prestamoService.devolverPrestamo(1L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void devolverPrestamo_lanza404_siPrestamoNoExiste() {
        when(prestamoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> prestamoService.devolverPrestamo(99L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void devolverPrestamo_incrementaStockDelLibro() {
        Prestamo prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setEstado(EstadoPrestamo.ACTIVO);
        prestamo.setLibro(libro);
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        prestamoService.devolverPrestamo(1L);

        verify(libroService).guardarLibro(argThat(l -> l.getCantidadDisponible() == 6));
    }

    @Test
    void devolverPrestamo_cambiaEstadoADEVUELTO_yRegistraFecha() {
        Prestamo prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setEstado(EstadoPrestamo.ACTIVO);
        prestamo.setLibro(libro);
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Prestamo resultado = prestamoService.devolverPrestamo(1L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoPrestamo.DEVUELTO);
        assertThat(resultado.getFechaDevolucion()).isEqualTo(LocalDate.now());
    }
}
