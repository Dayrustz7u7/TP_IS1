package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoAbiertoDTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestPartidoPreviewController {

    @Mock
    private CanchaService canchaService;

    @Mock
    private PartidoService partidoService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PartidoRepository partidoRepository;

    @Mock
    private Model model;

    @Mock
    private JwtUserDetails userDetails;

    @InjectMocks
    private PartidoPreviewController partidoPreviewController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testMostrarFormularioCrearPartido() {
        Long canchaId = 1L;
        String fecha = "2023-10-01";
        String horaInicio = "10:00";
        String horaFin = "12:00";

        Cancha cancha = new Cancha();
        cancha.setNombre("Cancha 1");
        cancha.setZona("Zona A");

        when(canchaService.obtenerCanchaPorId(canchaId)).thenReturn(Optional.of(cancha));

        String viewName = partidoPreviewController.mostrarFormularioCrearPartido(canchaId, fecha, horaInicio, horaFin, model);

        assertEquals("crearPartido", viewName);
        verify(model).addAttribute(eq("canchaNombre"), eq("Cancha 1"));
        verify(model).addAttribute(eq("zona"), eq("Zona A"));
    }

    @Test
    void testMostrarFormularioCrearPartidoCerrado() {
        Long canchaId = 1L;
        String fecha = "2023-10-01";
        String horaInicio = "10:00";
        String horaFin = "12:00";

        Cancha cancha = new Cancha();
        cancha.setNombre("Cancha 1");
        cancha.setZona("Zona A");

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
        when(canchaService.obtenerCanchaPorId(canchaId)).thenReturn(Optional.of(cancha));
        when(userDetails.username()).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(partidoService.obtenerEquiposDelUsuario(user)).thenReturn(List.of());

        String viewName = partidoPreviewController.mostrarFormularioCrearPartidoCerrado(canchaId, fecha, horaInicio, horaFin, model, userDetails);

        assertEquals("crearPartidoCerrado", viewName);
        verify(model).addAttribute(eq("canchaNombre"), eq("Cancha 1"));
        verify(model).addAttribute(eq("zona"), eq("Zona A"));
        verify(model).addAttribute(eq("equiposDisponibles"), eq(List.of()));
    }

    @Test
    void testBuscarPartidosAbiertos() {
        Partido partido = new Partido();
        partido.setEstado(EstadoPartido.PENDIENTE); // Inicializar el estado para evitar NullPointerException
        partido.setJugadoresInscriptos(new ArrayList<>()); // Inicializar la lista para evitar NullPointerException

        when(partidoService.obtenerPartidosConCupoDisponible()).thenReturn(List.of(partido));

        List<PartidoAbiertoDTO> result = partidoPreviewController.buscarPartidosAbiertos();

        assertEquals(1, result.size());
        assertNotNull(partido.getJugadoresInscriptos(), "La lista de jugadores inscriptos no debe ser null");
    }

    @Test
    void testObtenerReservasUsuario() {
        User dummyUser = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );

        when(userDetails.username()).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(dummyUser));
        when(partidoService.obtenerPartidosConCupoDisponible()).thenReturn(List.of());
        when(partidoService.partidosUsuarioInscripto(dummyUser, List.of())).thenReturn(List.of());

        ResponseEntity<List<PartidoAbiertoDTO>> response = partidoPreviewController.obtenerReservasUsuario(userDetails);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().isEmpty());
    }
}