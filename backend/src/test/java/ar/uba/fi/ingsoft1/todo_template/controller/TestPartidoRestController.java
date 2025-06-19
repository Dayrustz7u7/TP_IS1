package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestPartidoRestController {

    @Mock
    private PartidoService partidoService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PartidoRestController partidoRestController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrearReserva_UsuarioAutenticado() {
        // Configuración
        CrearPartidoRequestDTO requestDTO = new CrearPartidoRequestDTO(1L, "2023-10-01", "10:00", "12:00", 5, 10, null);
        User user = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        Partido partido = new Partido();
        partido.setJugadoresInscriptos(new ArrayList<>());
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(partidoService.crearReserva(any(CrearPartidoRequestDTO.class)))
                .thenReturn(Optional.of(partido));

        // Ejecución
        ResponseEntity<PartidoResponseDTO> response = partidoRestController.crearReserva(requestDTO);

        // Verificación
        assertEquals(201, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        verify(partidoService, times(1)).crearReserva(any(CrearPartidoRequestDTO.class));
    }

    @Test
    void testCrearReserva_UsuarioNoAutenticado() {
        // Configuración
        CrearPartidoRequestDTO requestDTO = new CrearPartidoRequestDTO(1L, "2023-10-01", "10:00", "12:00", 5, 10, null);

        // Simulación del contexto de seguridad con Authentication como null
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(null);

        // Ejecución
        ResponseEntity<PartidoResponseDTO> response = partidoRestController.crearReserva(requestDTO);

        // Verificación
        assertEquals(401, response.getStatusCodeValue());
        verify(partidoService, never()).crearReserva(any(CrearPartidoRequestDTO.class));
    }

    @Test
    void testInscribirse_Exitoso() {
        // Configuración
        Long partidoId = 1L;
        JwtUserDetails userDetails = mock(JwtUserDetails.class);
        when(userDetails.username()).thenReturn("dummyEmail@example.com");

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findByEmail("dummyEmail@example.com")).thenReturn(Optional.of(new User()));
        when(partidoService.inscribirseAPartido(eq(partidoId), any(User.class))).thenReturn(true);

        // Ejecución
        ResponseEntity<String> response = partidoRestController.inscribirse(partidoId, authentication);

        // Verificación
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Inscripción exitosa", response.getBody());
    }

    @Test
    void testDarseDeBaja_NoAutenticado() {
        // Configuración
        Long partidoId = 1L;

        when(authentication.getPrincipal()).thenReturn(null);

        // Ejecución
        ResponseEntity<String> response = partidoRestController.darseDeBaja(partidoId, authentication);

        // Verificación
        assertEquals(401, response.getStatusCodeValue());
        assertEquals("No autenticado", response.getBody());
    }

    @Test
    void testDashboardReservas_Admin() {
        // Configuración
        Cancha cancha = new Cancha();
        cancha.setNombre("Cancha 1");
        User dummyOrganizador = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );

        Partido partido = new Partido(dummyOrganizador);
        partido.setCancha(cancha);


        when(partidoService.obtenerTodos()).thenReturn(List.of(partido));

        // Ejecución
        ResponseEntity<List<ReservaDashboardDTO>> response = partidoRestController.dashboardReservas();

        // Verificación
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
    }
}