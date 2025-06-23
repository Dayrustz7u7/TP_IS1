package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;

import java.time.LocalDate;
import java.time.LocalTime;

public record PartidoResponseDTO(
        Long id,
        Cancha cancha,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        boolean esPartidoAbierto,
        int minJugadores,
        int maxJugadores,
        int JugadoresInscriptos
) {
    public PartidoResponseDTO(Partido partido) {
        this(
                partido.getId(),
                partido.getCancha(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsPartidoAbierto(),
                partido.getMinJugadores(),
                partido.getMaxJugadores(),
                partido.getJugadoresInscriptos().size()
        );
    }
}
