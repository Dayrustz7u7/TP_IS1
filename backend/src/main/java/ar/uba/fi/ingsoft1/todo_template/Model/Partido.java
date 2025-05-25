package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


@Entity
public class Partido {
    @Id

    @GeneratedValue
    private Long id;

    @ManyToOne
    private Cancha cancha;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin; // si es necesario

    @ManyToOne
    private User organizador; //en un futuro sera usuario
    private boolean esPartidoAbierto;
    private int minJugadores;
    private int cantidadJugadores;
    private int maxJugadores;

    @ManyToMany
    private List<User> jugadoresInscriptos;
    private EstadoPartido estado;

    public Partido() {}

    public Partido(User organizador) {
        this.organizador = organizador;
        this.estado = EstadoPartido.FINALIZADO;
        this.jugadoresInscriptos = new ArrayList<>();
    }


    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setHora(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public void setPartidoAbierto() {
        this.esPartidoAbierto = true;
    }

    public void setPartidoCerrado() {
        this.esPartidoAbierto = false;
    }

    public void setMinCantidadJugadores(int minCantidadJugadores){
        this.minJugadores = minCantidadJugadores;
    }
    public void setMaxCantidadJugadores(int maxCantidadJugadores){
        this.maxJugadores = maxCantidadJugadores;
    }
}


