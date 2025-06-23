package ar.uba.fi.ingsoft1.todo_template.Service;

import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class HorarioService {

    public List<String> generarHorariosDisponibles(LocalTime inicio, LocalTime fin) {
        List<String> horarios = new ArrayList<>();
        LocalTime actual = inicio;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        while (!actual.isAfter(fin.minusHours(1))) {
            horarios.add(actual.format(formatter));
            actual = actual.plusHours(1);
        }

        return horarios;
    }
}

