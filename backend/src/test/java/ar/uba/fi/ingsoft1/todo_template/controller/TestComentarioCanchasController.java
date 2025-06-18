package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioCanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioCancha;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Service.ComentarioService;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestComentarioCanchasController {

    @Mock
    private ComentarioService comentarioService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ComentarioCanchasController comentarioCanchasController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testListarComentarios() {
        Long canchaId = 1L;
        List<ComentarioCanchaDTO> mockComentarios = Arrays.asList(new ComentarioCanchaDTO(new ComentarioCancha()), new ComentarioCanchaDTO(new ComentarioCancha()));
        when(comentarioService.obtenerComentariosDeCancha(canchaId)).thenReturn(mockComentarios);

        List<ComentarioCanchaDTO> result = comentarioCanchasController.listarComentarios(canchaId);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(comentarioService, times(1)).obtenerComentariosDeCancha(canchaId);
    }

    @Test
    void testAgregarComentarioCanchas_UsuarioAutenticado() {
        Long canchaId = 1L;
        Map<String, Object> payload = new HashMap<>();
        payload.put("texto", "Buen comentario");
        payload.put("puntaje", 5);

        JwtUserDetails userDetails = mock(JwtUserDetails.class);
        when(userDetails.username()).thenReturn("test@example.com");

        User mockUser = new User();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(mockUser));

        ResponseEntity<String> response = comentarioCanchasController.agregarComentarioCanchas(canchaId, payload, userDetails);

        assertEquals(ResponseEntity.ok().build(), response);
        verify(comentarioService, times(1)).agregarComentarioCanchas(canchaId, "Buen comentario", 5, mockUser);
    }

    @Test
    void testAgregarComentarioCanchas_UsuarioNoAutenticado() {
        Long canchaId = 1L;
        Map<String, Object> payload = new HashMap<>();

        ResponseEntity<String> response = comentarioCanchasController.agregarComentarioCanchas(canchaId, payload, null);

        assertEquals(ResponseEntity.status(401).build(), response);
        verifyNoInteractions(comentarioService);
    }

    @Test
    void testAgregarComentarioCanchas_UsuarioNoEncontrado() {
        Long canchaId = 1L;
        Map<String, Object> payload = new HashMap<>();
        JwtUserDetails userDetails = mock(JwtUserDetails.class);
        when(userDetails.username()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        ResponseEntity<String> response = comentarioCanchasController.agregarComentarioCanchas(canchaId, payload, userDetails);

        assertEquals(ResponseEntity.status(404).build(), response);
        verifyNoInteractions(comentarioService);
    }
}