package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;

import java.time.LocalDate;
import java.time.LocalTime;

public class PartidoAbiertoDTO {
    public Long id;
    public String canchaNombre;
    public String zona;
    public String tipoCesped;
    public Boolean techada;
    public LocalDate fecha;
    public LocalTime horaInicio;
    public LocalTime horaFin;
    public int jugadoresInscriptos;
    public int maxJugadores;
    public String estado;

    public PartidoAbiertoDTO(Partido partido) {
        this.id = partido.getId();
        Cancha cancha = partido.getCancha();

        if (cancha != null) {
            this.canchaNombre = cancha.getNombre();
            this.zona = cancha.getZona();
            this.tipoCesped = cancha.getTipoCesped();
            this.techada = cancha.isTechada();
        } else {
            this.canchaNombre = "Cancha no especificada";
            this.zona = "Desconocida";
            this.tipoCesped = "Desconocido";
            this.techada = false;
        }

        this.fecha = partido.getFecha();
        this.horaInicio = partido.getHoraInicio();
        this.horaFin = partido.getHoraFin();
        this.jugadoresInscriptos = partido.getJugadoresInscriptos().size();
        this.maxJugadores = partido.getMaxJugadores();
        this.estado = partido.getEstado().toString();
    }
}