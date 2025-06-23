package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.EstadisticasOcupacionDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestEstadisticasService {

    @Mock
    private CanchaRepository canchaRepository;

    @Mock
    private PartidoRepository partidoRepository;

    @Mock
    private HorarioService horarioService;

    @InjectMocks
    private EstadisticasService estadisticasService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testObtenerEstadisticasPorFecha() {
        LocalDate fecha = LocalDate.now();
        Cancha cancha = new Cancha(
                "Cancha Independiente",
                "Caballito",
                "Natural",
                false,
                "Av. Rivadavia 3456",
                "Cancha tradicional al aire libre",
                "https://placehold.co/400x300/8B0000/FFFFFF?text=Cancha+4",
                true);
        List<Cancha> canchas = Arrays.asList(cancha);

        when(canchaRepository.findAll()).thenReturn(canchas);
        when(horarioService.generarHorariosDisponibles(cancha.getHoraApertura(), cancha.getHoraCierre()))
                .thenReturn(Arrays.asList("08:00", "09:00", "10:00"));
        when(partidoRepository.countByCanchaAndFechaAndEstado(cancha, fecha, EstadoPartido.CONFIRMADO)).thenReturn(2L);
        when(partidoRepository.countByCanchaAndFechaAndEstado(cancha, fecha, EstadoPartido.PENDIENTE)).thenReturn(1L);
        when(partidoRepository.countByCanchaAndFechaAndEstado(cancha, fecha, EstadoPartido.CANCELADO)).thenReturn(1L);

        List<EstadisticasOcupacionDTO> estadisticas = estadisticasService.obtenerEstadisticasPorFecha(fecha);

        assertEquals(1, estadisticas.size());
        EstadisticasOcupacionDTO dto = estadisticas.get(0);
        assertEquals(3, dto.getTotalSlots());
        assertEquals(3, dto.getSlotsOcupados());
        assertEquals(2, dto.getReservasConfirmadas());
        assertEquals(1, dto.getReservasPendientes());
        assertEquals(1, dto.getReservasCanceladas());
    }

    @Test
    void testObtenerEstadisticasPorRangoFechas() {
        User usuario = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        LocalDate fechaInicio = LocalDate.now();
        LocalDate fechaFin = fechaInicio.plusDays(2);
        Cancha cancha = new Cancha(
                "Cancha Independiente",
                "Caballito",
                "Natural",
                false,
                "Av. Rivadavia 3456",
                "Cancha tradicional al aire libre",
                "https://placehold.co/400x300/8B0000/FFFFFF?text=Cancha+4",
                true);
        List<Cancha> canchas = Arrays.asList(cancha);
        Partido partido = new Partido();
        partido.setEstado(EstadoPartido.CONFIRMADO);
        Partido partido2 = new Partido();
        partido2.setEstado(EstadoPartido.PENDIENTE);
        Partido partido3 = new Partido();
        partido3.setEstado(EstadoPartido.CANCELADO);

        when(canchaRepository.findAll()).thenReturn(canchas);
        when(horarioService.generarHorariosDisponibles(cancha.getHoraApertura(), cancha.getHoraCierre()))
                .thenReturn(Arrays.asList("08:00", "09:00", "10:00"));
        when(partidoRepository.findByCanchaAndFechaBetween(cancha, fechaInicio, fechaFin))
                .thenReturn(Arrays.asList(
                        partido,
                        partido2,
                        partido3
                ));

        List<EstadisticasOcupacionDTO> estadisticas = estadisticasService.obtenerEstadisticasPorRangoFechas(fechaInicio, fechaFin);

        assertEquals(1, estadisticas.size());
        EstadisticasOcupacionDTO dto = estadisticas.get(0);
        assertEquals(9, dto.getTotalSlots());
        assertEquals(2, dto.getSlotsOcupados());
        assertEquals(1, dto.getReservasConfirmadas());
        assertEquals(1, dto.getReservasPendientes());
        assertEquals(1, dto.getReservasCanceladas());
    }
}