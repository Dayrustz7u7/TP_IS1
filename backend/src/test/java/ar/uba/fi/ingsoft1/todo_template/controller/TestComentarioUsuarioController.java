package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioUsuarioDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioUsuario;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Service.ComentarioService;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComentarioUsuarioController.class)
public class TestComentarioUsuarioController {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ComentarioService comentarioService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        Mockito.reset(comentarioService, userRepository, jwtService);
    }

    @Test
    @WithMockUser
    void testListarComentarios() throws Exception {
        Long usuarioId = 1L;
        ComentarioUsuario comentario = new ComentarioUsuario();
        comentario.setTexto("Texto");
        comentario.setPuntaje(5);
        List<ComentarioUsuarioDTO> comentarios = List.of(new ComentarioUsuarioDTO(comentario));
        when(comentarioService.obtenerComentariosDelUsuario(usuarioId)).thenReturn(comentarios);

        mockMvc.perform(get("/users/{userId}/comentarios", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texto").value("Texto"))
                .andExpect(jsonPath("$[0].puntaje").value(5));

        verify(comentarioService, times(1)).obtenerComentariosDelUsuario(usuarioId);
    }

}