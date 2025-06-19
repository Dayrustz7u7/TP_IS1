package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.*;
import ar.uba.fi.ingsoft1.todo_template.Repository.*;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.testcontainers.shaded.org.apache.commons.lang3.ObjectUtils;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestPartidoService {

    private PartidoRepository partidoRepository;
    private CanchaRepository canchaRepository;
    private UserRepository userRepository;
    private EquipoRepository equipoRepository;
    private PartidoService partidoService;

    @BeforeEach
    void setUp() {
        partidoRepository = mock(PartidoRepository.class);
        canchaRepository = mock(CanchaRepository.class);
        userRepository = mock(UserRepository.class);
        equipoRepository = mock(EquipoRepository.class);
        partidoService = new PartidoService(partidoRepository, canchaRepository, userRepository, equipoRepository);
    }

    @Test
    void testCrearReserva_CanchaNoEncontrada() {
        CrearPartidoRequestDTO dto = new CrearPartidoRequestDTO(
                Long.valueOf(1), // Ajuste para cumplir con el tipo Long
                "2023-10-01",
                "10:00",
                "12:00",
                Integer.valueOf(10), // Ajuste para cumplir con el tipo Integer
                Integer.valueOf(20), // Ajuste para cumplir con el tipo Integer
                null // Último argumento opcional
        );
        when(canchaRepository.findById(dto.canchaId())).thenReturn(Optional.empty());

        Optional<Partido> resultado = partidoService.crearReserva(dto);

        assertTrue(resultado.isEmpty());
        verify(canchaRepository).findById(dto.canchaId());
    }

    @Test
    void testCrearReserva_Exito() {
        CrearPartidoRequestDTO dto = new CrearPartidoRequestDTO(
                Long.valueOf(1),
                "2023-10-01",
                "10:00",
                "12:00",
                Integer.valueOf(10),
                Integer.valueOf(20),
                null
        );
        Cancha cancha = new Cancha();
        User organizador = new User();
        when(canchaRepository.findById(dto.canchaId())).thenReturn(Optional.of(cancha));
        when(userRepository.findById(dto.organizadorId())).thenReturn(Optional.of(organizador));
        when(partidoRepository.existsByCanchaAndFechaAndHoraInicioAndHoraFin(
                cancha, LocalDate.parse(dto.fecha()), LocalTime.parse(dto.horaInicio()), LocalTime.parse(dto.horaFin())
        )).thenReturn(false);
        when(partidoRepository.save(any(Partido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Partido> resultado = partidoService.crearReserva(dto);

        assertTrue(resultado.isPresent());
        assertEquals(cancha, resultado.get().getCancha());
        assertEquals(organizador, resultado.get().getOrganizador());
        verify(partidoRepository).save(any(Partido.class));
    }

    @Test
    void testInscribirseAPartido_Exito() {
        try {


            Long partidoId = 1L;
            User user = new User(
                    "admin",
                    "password",
                    "Administrador",
                    "admin@golazo.com",
                    "30",
                    "Masculino",
                    "Palermo",
                    "https://via.placeholder.com/150x150/007bff/ffffff?text=Admin"
            );
            User user2 = new User(
                    "admin",
                    "password",
                    "pepe",
                    "admin@golazo.com",
                    "30",
                    "Masculino",
                    "Palermo",
                    "https://via.placeholder.com/150x150/007bff/ffffff?text=Admin"
            );
            Field idField = User.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(user2, 2L);

            Partido partido = new Partido();
            partido.setMaxCantidadJugadores(10);
            partido.setJugadoresInscriptos(new ArrayList<>(List.of(user)));

            when(partidoRepository.findById(partidoId)).thenReturn(Optional.of(partido));
            when(userRepository.findById(user2.getId())).thenReturn(Optional.of(user2)); // Corregir aquí
            when(partidoRepository.save(any(Partido.class))).thenAnswer(invocation -> invocation.getArgument(0));

            boolean resultado = partidoService.inscribirseAPartido(partidoId, user2);

            assertTrue(resultado); // Verifica que el resultado sea true
            assertTrue(partido.getJugadoresInscriptos().contains(user2)); // Verifica que el usuario esté inscrito
            verify(partidoRepository).save(partido);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Error al establecer el campo id: " + e.getMessage());
        }
    }

    @Test
    void testCancelarReserva_Exito() throws ItemNotFoundException {
        Long partidoId = 1L;
        Partido partido = new Partido();
        partido.setEstado(EstadoPartido.PENDIENTE);

        when(partidoRepository.findById(partidoId)).thenReturn(Optional.of(partido));

        boolean resultado = partidoService.cancelarReserva(partidoId, "Motivo");

        assertTrue(resultado);
        assertEquals(EstadoPartido.CANCELADO, partido.getEstado());
        verify(partidoRepository).save(partido);
    }

    @Test
    void testObtenerPartidosAbiertos() {
        User user = new User(
                "admin",
                "password",
                "Administrador",
                "admin@golazo.com",
                "30",
                "Masculino",
                "Palermo",
                "https://via.placeholder.com/150x150/007bff/ffffff?text=Admin"
        );
        Partido partido1 = new Partido();
        partido1.setPartidoAbierto();
        partido1.setEstado(EstadoPartido.PENDIENTE);
        partido1.setJugadoresInscriptos(new ArrayList<>(List.of(user)));


        Partido partido2 = new Partido();
        partido2.setEstado(EstadoPartido.PENDIENTE);
        partido2.setPartidoCerrado();
        partido2.setJugadoresInscriptos(new ArrayList<>(List.of(user)));

        when(partidoRepository.findAll()).thenReturn(List.of(partido1, partido2));

        List<PartidoAbiertoDTO> resultado = partidoService.obtenerPartidosAbiertos();

        assertEquals(1, resultado.size());
        verify(partidoRepository).findAll();
    }
}