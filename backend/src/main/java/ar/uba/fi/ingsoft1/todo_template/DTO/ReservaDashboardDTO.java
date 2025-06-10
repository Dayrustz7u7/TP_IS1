package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaDashboardDTO {
    public Long id;
    public String canchaNombre;
    public LocalDate fecha;
    public LocalTime horaInicio;
    public LocalTime horaFin;
    public boolean esPartidoAbierto;
    public EstadoPartido estado;
    private String nombreOrganizador;


    public ReservaDashboardDTO(Long id, String canchaNombre, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, boolean esPartidoAbierto, EstadoPartido estado, String nombreOrganizador) {
        this.id = id;
        this.canchaNombre = canchaNombre;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.esPartidoAbierto = esPartidoAbierto;
        this.estado = estado;
        this.nombreOrganizador = nombreOrganizador;
    }

    public String getNombreOrganizador() {
        return nombreOrganizador;
    }
}
