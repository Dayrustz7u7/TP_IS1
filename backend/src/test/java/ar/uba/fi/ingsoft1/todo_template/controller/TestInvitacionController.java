package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.Model.Invitacion;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.InvitacionRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.EmailService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestInvitacionController {

    @Mock
    private PartidoRepository partidoRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private InvitacionRepository invitacionRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private Authentication authentication;

    private InvitacionController invitacionController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        invitacionController = new InvitacionController(partidoRepository, userRepository, invitacionRepository, emailService);
    }

    @Test
    void testInvitarAUsuariosNoRegistrados_UsuarioNoAutenticado() {
        when(authentication.getPrincipal()).thenReturn(null);

        ResponseEntity<String> response = invitacionController.invitarAUsuariosNoRegistrados(1L, "test@example.com", authentication);

        assertEquals(401, response.getStatusCodeValue());
    }

    @Test
    void testInvitarAUsuariosNoRegistrados_DatosInvalidos() {
        JwtUserDetails userDetails = new JwtUserDetails("user@example.com", "USER");
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(partidoRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<String> response = invitacionController.invitarAUsuariosNoRegistrados(1L, "test@example.com", authentication);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Datos inválidos.", response.getBody());
    }

    @Test
    void testInvitarAUsuariosNoRegistrados_InvitacionEnviada() {
        JwtUserDetails userDetails = new JwtUserDetails("user@example.com", "USER");
        User remitente = new User();
        Partido partido = new Partido();
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(remitente));
        when(partidoRepository.findById(1L)).thenReturn(Optional.of(partido));

        ResponseEntity<String> response = invitacionController.invitarAUsuariosNoRegistrados(1L, "test@example.com", authentication);

        verify(invitacionRepository, times(1)).save(any(Invitacion.class));
        verify(emailService, times(1)).send(eq("test@example.com"), eq("Te invitaron a un partido"), contains("Registrate aquí:"));
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Invitación enviada", response.getBody());
    }
}