import ar.uba.fi.ingsoft1.todo_template.Service.HorarioService;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestHorarioService {

    @Test
    public void testGenerarHorariosDisponibles() {
        HorarioService horarioService = new HorarioService();

        LocalTime inicio = LocalTime.of(8, 0);
        LocalTime fin = LocalTime.of(12, 0);

        List<String> horarios = horarioService.generarHorariosDisponibles(inicio, fin);

        assertEquals(4, horarios.size());
        assertEquals("08:00", horarios.get(0));
        assertEquals("09:00", horarios.get(1));
        assertEquals("10:00", horarios.get(2));
        assertEquals("11:00", horarios.get(3));
    }

    @Test
    public void testGenerarHorariosSinResultados() {
        HorarioService horarioService = new HorarioService();

        LocalTime inicio = LocalTime.of(12, 0);
        LocalTime fin = LocalTime.of(12, 0);

        List<String> horarios = horarioService.generarHorariosDisponibles(inicio, fin);

        assertEquals(0, horarios.size());
    }
}