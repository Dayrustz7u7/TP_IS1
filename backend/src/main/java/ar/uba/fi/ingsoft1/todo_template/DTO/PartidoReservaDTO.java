package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public record PartidoReservaDTO(
        Long id,
        String tipo, // "abierto" o "cerrado"
        String canchaNombre,
        String zona,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        int jugadoresInscriptos,
        int maxJugadores,
        List<String> jugadoresNombres,
        List<String> equiposNombres,
        String estado
) {
    public PartidoReservaDTO(Partido partido) {
        this(
                partido.getId(),
                partido.isEsPartidoAbierto() ? "abierto" : "cerrado",
                partido.getCancha().getNombre(),
                partido.getCancha().getZona(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.getJugadoresInscriptos().size(),
                partido.getMaxJugadores(),
                partido.isEsPartidoAbierto() ? partido.getJugadoresInscriptos().stream().map(User::getUsername).toList() : List.of(),
                !partido.isEsPartidoAbierto() ? partido.getEquiposInscriptos().stream().map(Equipo::getNombre).toList() : List.of(),
                partido.getEstado().toString()
        );
    }
}

