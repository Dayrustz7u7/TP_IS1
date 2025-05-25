package ar.uba.fi.ingsoft1.todo_template.Service;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;

import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.LocalDate;

@Service
public class PartidoService {
    private PartidoRepository partidoRepository;

    public Partido crearPartidoAbierto(Cancha cancha, LocalDate fecha, LocalTime hora, int minCantidadJugadores,
                                       int maxCantidadJugadores, User organizador) {
        Partido partido = new Partido(organizador);
        partido.setCancha(cancha);
        partido.setFecha(fecha);
        partido.setHora(hora);
        partido.setMinCantidadJugadores(minCantidadJugadores);
        partido.setMaxCantidadJugadores(maxCantidadJugadores);
        partido.setPartidoAbierto();

        return partidoRepository.save(partido);
    }
}
