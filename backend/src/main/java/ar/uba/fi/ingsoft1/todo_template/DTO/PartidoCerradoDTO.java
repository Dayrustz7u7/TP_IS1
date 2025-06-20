package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class PartidoCerradoDTO {
    public Long id;
    public String canchaNombre;
    public String zona;
    public LocalDate fecha;
    public LocalTime horaInicio;
    public LocalTime horaFin;
    public List<String> equiposNames;

    public PartidoCerradoDTO(Partido partido) {
        this.id = partido.getId();
        Cancha cancha = partido.getCancha();
        this.canchaNombre = cancha != null ? cancha.getNombre() : "Desconocida";
        this.zona = cancha != null ? cancha.getZona() : "Desconocida";
        this.fecha = partido.getFecha();
        this.horaInicio = partido.getHoraInicio();
        this.horaFin = partido.getHoraFin();
        this.equiposNames = partido.getEquiposInscriptos() != null
                ? partido.getEquiposInscriptos().stream()
                .map(Equipo::getNombre)
                .collect(Collectors.toList())
                : List.of();
    }
}


