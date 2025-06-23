package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestEstadoPartidoService {

    private PartidoRepository partidoRepository;
    private EstadoPartidoService estadoPartidoService;

    @BeforeEach
    void setUp() {
        partidoRepository = mock(PartidoRepository.class);
        estadoPartidoService = new EstadoPartidoService(partidoRepository);
    }

    @Test
    void testActualizarEstadosPartidos() {
        // Configurar datos de prueba
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = LocalTime.now();

        Partido partidoPendiente = mock(Partido.class);
        when(partidoPendiente.getEstado()).thenReturn(EstadoPartido.PENDIENTE);
        when(partidoPendiente.getFecha()).thenReturn(hoy.minusDays(1));

        Partido partidoConfirmado = mock(Partido.class);
        when(partidoConfirmado.getEstado()).thenReturn(EstadoPartido.CONFIRMADO);
        when(partidoConfirmado.getFecha()).thenReturn(hoy);
        when(partidoConfirmado.getHoraFin()).thenReturn(ahora.minusHours(1));

        List<Partido> partidos = List.of(partidoPendiente, partidoConfirmado);

        when(partidoRepository.findByEstadoIn(List.of(EstadoPartido.PENDIENTE, EstadoPartido.CONFIRMADO)))
                .thenReturn(partidos);

        // Ejecutar el método
        estadoPartidoService.actualizarEstadosPartidos();

        // Verificar que los estados se actualizaron
        verify(partidoPendiente, times(1)).setEstado(EstadoPartido.FINALIZADO);
        verify(partidoConfirmado, times(1)).setEstado(EstadoPartido.FINALIZADO);
    }
}