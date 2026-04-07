package com.ucenfotec.biblioteca.service;

import com.ucenfotec.biblioteca.dto.RegistroRequest;
import com.ucenfotec.biblioteca.entity.Usuario;
import com.ucenfotec.biblioteca.enums.Rol;
import com.ucenfotec.biblioteca.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private RegistroRequest request;

    @BeforeEach
    void setUp() {
        request = new RegistroRequest("Juan Pérez", "112233445", "juan@test.com", "pass123");
    }

    @Test
    void registrar_asignaRolUSER_porDefecto() {
        when(usuarioRepository.existsByCedula("112233445")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.registrar(request);

        assertThat(resultado.getRol()).isEqualTo(Rol.USER);
    }

    @Test
    void registrar_guardaLosDatosDeLaSolicitud() {
        when(usuarioRepository.existsByCedula("112233445")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.registrar(request);

        assertThat(resultado.getNombre()).isEqualTo("Juan Pérez");
        assertThat(resultado.getCedula()).isEqualTo("112233445");
        assertThat(resultado.getEmail()).isEqualTo("juan@test.com");
        assertThat(resultado.getPassword()).isEqualTo("pass123");
    }

    @Test
    void registrar_lanza409_siCedulaYaExiste() {
        when(usuarioRepository.existsByCedula("112233445")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.registrar(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void buscarPorCedula_retornaUsuario_siExiste() {
        Usuario usuario = new Usuario();
        usuario.setCedula("112233445");
        when(usuarioRepository.findByCedula("112233445")).thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado = usuarioService.buscarPorCedula("112233445");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getCedula()).isEqualTo("112233445");
    }

    @Test
    void buscarPorCedula_retornaVacio_siNoExiste() {
        when(usuarioRepository.findByCedula("000")).thenReturn(Optional.empty());

        Optional<Usuario> resultado = usuarioService.buscarPorCedula("000");

        assertThat(resultado).isEmpty();
    }
}
