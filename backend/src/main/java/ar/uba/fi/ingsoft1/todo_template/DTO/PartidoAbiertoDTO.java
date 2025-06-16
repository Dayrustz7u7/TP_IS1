package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;

import java.time.LocalDate;
import java.time.LocalTime;

public class PartidoAbiertoDTO {
    public Long id;
    public String canchaNombre;
    public String zona;
    public LocalDate fecha;
    public LocalTime horaInicio;
    public LocalTime horaFin;
    public int jugadoresInscriptos;
    public int maxJugadores;
    public String estado;

    public PartidoAbiertoDTO(Partido partido) {
        this.id = partido.getId();
        Cancha cancha = partido.getCancha();
        this.canchaNombre = cancha.getNombre();
        this.zona = cancha != null ? cancha.getZona() : "Desconocida";
        this.fecha = partido.getFecha();
        this.horaInicio = partido.getHoraInicio();
        this.horaFin = partido.getHoraFin();
        this.jugadoresInscriptos = partido.getJugadoresInscriptos().size();
        this.maxJugadores = partido.getMaxJugadores();
        this.estado = partido.getEstado().toString();
    }
}
