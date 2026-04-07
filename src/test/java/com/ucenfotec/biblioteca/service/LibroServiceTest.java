package com.ucenfotec.biblioteca.service;

import com.ucenfotec.biblioteca.dto.StockRequest;
import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.enums.Categoria;
import com.ucenfotec.biblioteca.repository.LibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroService libroService;

    private Libro libro;

    @BeforeEach
    void setUp() {
        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("Clean Code");
        libro.setAutor("Robert Martin");
        libro.setIsbn("978-0132350884");
        libro.setCantidadDisponible(5);
        libro.setCategoria(Categoria.TECNOLOGIA);
    }

    @Test
    void obtenerLibroPorId_retornaLibro_siExiste() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        Libro resultado = libroService.obtenerLibroPorId(1L);

        assertThat(resultado.getTitulo()).isEqualTo("Clean Code");
    }

    @Test
    void obtenerLibroPorId_lanza404_siNoExiste() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libroService.obtenerLibroPorId(99L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void listarLibros_retornaTodosLosLibros() {
        when(libroRepository.findAll()).thenReturn(List.of(libro));

        List<Libro> resultado = libroService.listarLibros();

        assertThat(resultado).hasSize(1);
    }

    @Test
    void buscarLibroPorTitulo_usaBusquedaParcialIgnorandoMayusculas() {
        when(libroRepository.findByTituloContainingIgnoreCase("clean")).thenReturn(List.of(libro));

        List<Libro> resultado = libroService.buscarLibroPorTitulo("clean");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTitulo()).isEqualTo("Clean Code");
    }

    @Test
    void actualizarLibro_modificaTodosLosCampos() {
        Libro actualizado = new Libro();
        actualizado.setTitulo("The Pragmatic Programmer");
        actualizado.setAutor("Andrew Hunt");
        actualizado.setIsbn("978-0201616224");
        actualizado.setCantidadDisponible(3);
        actualizado.setCategoria(Categoria.TECNOLOGIA);

        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Libro resultado = libroService.actualizarLibro(1L, actualizado);

        assertThat(resultado.getTitulo()).isEqualTo("The Pragmatic Programmer");
        assertThat(resultado.getAutor()).isEqualTo("Andrew Hunt");
        assertThat(resultado.getCantidadDisponible()).isEqualTo(3);
    }

    @Test
    void actualizarStockLibros_soloModificaCantidadDisponible() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Libro resultado = libroService.actualizarStockLibros(1L, new StockRequest(10));

        assertThat(resultado.getCantidadDisponible()).isEqualTo(10);
        assertThat(resultado.getTitulo()).isEqualTo("Clean Code"); // otros campos sin cambio
    }
}
