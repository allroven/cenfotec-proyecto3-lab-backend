package com.ucenfotec.biblioteca.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucenfotec.biblioteca.config.SecurityConfig;
import com.ucenfotec.biblioteca.dto.RegistroRequest;
import com.ucenfotec.biblioteca.service.LibroService;
import com.ucenfotec.biblioteca.service.PrestamoService;
import com.ucenfotec.biblioteca.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, LibroController.class, PrestamoController.class})
@Import(SecurityConfig.class)
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private LibroService libroService;

    @MockitoBean
    private PrestamoService prestamoService;

    // ── POST /auth/registro → público (sin autenticación) ─────────────────

    @Test
    void registro_esPublico_sinAutenticacion() throws Exception {
        RegistroRequest request = new RegistroRequest("Test", "111111111", "t@t.com", "pass");
        when(usuarioService.registrar(any())).thenReturn(null);

        mockMvc.perform(post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    // ── GET endpoints → requieren autenticación (401 si no hay credenciales) ─

    @Test
    void getLibros_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/libros"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getLibroPorId_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/libros/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getPrestamosUsuario_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/prestamos/usuario/112233445"))
                .andExpect(status().isUnauthorized());
    }

    // ── GET endpoints → accesibles para USER autenticado ──────────────────

    @Test
    @WithMockUser(roles = "USER")
    void getLibros_conUserAutenticado_retorna200() throws Exception {
        when(libroService.listarLibros()).thenReturn(List.of());

        mockMvc.perform(get("/libros"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getLibroPorId_conUserAutenticado_retorna200() throws Exception {
        when(libroService.obtenerLibroPorId(1L)).thenReturn(null);
        // El servicio retorna null pero el status es 200 (prueba de autorización)
        mockMvc.perform(get("/libros/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getPrestamosUsuario_conUserAutenticado_retorna200() throws Exception {
        when(prestamoService.listarPrestamosActivosPorCedula("112233445")).thenReturn(List.of());

        mockMvc.perform(get("/prestamos/usuario/112233445"))
                .andExpect(status().isOk());
    }

    // ── POST/PUT/PATCH libros y préstamos → USER recibe 403 ───────────────

    @Test
    @WithMockUser(roles = "USER")
    void postLibro_conUserRole_retorna403() throws Exception {
        mockMvc.perform(post("/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void putLibro_conUserRole_retorna403() throws Exception {
        mockMvc.perform(put("/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void patchStockLibro_conUserRole_retorna403() throws Exception {
        mockMvc.perform(patch("/libros/1/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidadDisponible\":10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void postPrestamo_conUserRole_retorna403() throws Exception {
        mockMvc.perform(post("/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void patchDevolverPrestamo_conUserRole_retorna403() throws Exception {
        mockMvc.perform(patch("/prestamos/1/devolver"))
                .andExpect(status().isForbidden());
    }

    // ── POST/PUT/PATCH libros y préstamos → ADMIN tiene acceso ────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void postLibro_conAdminRole_retorna201() throws Exception {
        when(libroService.crearLibro(any())).thenReturn(null);

        mockMvc.perform(post("/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"T\",\"autor\":\"A\",\"isbn\":\"123\",\"cantidadDisponible\":1,\"categoria\":\"TECNOLOGIA\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postPrestamo_conAdminRole_retorna201() throws Exception {
        when(prestamoService.registrarPrestamo(any())).thenReturn(null);

        mockMvc.perform(post("/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cedula\":\"112233445\",\"libroId\":1}"))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void patchDevolverPrestamo_conAdminRole_retorna200() throws Exception {
        when(prestamoService.devolverPrestamo(1L)).thenReturn(null);

        mockMvc.perform(patch("/prestamos/1/devolver"))
                .andExpect(status().isOk());
    }
}
