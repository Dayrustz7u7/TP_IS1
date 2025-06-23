package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public record PartidoCerradoResponseDTO(
        Long id,
        Cancha cancha,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        List<String> equiposNames
) {
    public PartidoCerradoResponseDTO(Partido partido) {
        this(
                partido.getId(),
                partido.getCancha(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.getEquiposInscriptos() != null
                        ? partido.getEquiposInscriptos().stream()
                        .map(Equipo::getNombre)
                        .collect(Collectors.toList())
                        : List.of()
        );
    }
}

