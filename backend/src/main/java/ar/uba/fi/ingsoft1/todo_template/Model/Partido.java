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
    private LocalTime horaFin;

    @ManyToOne
    private User organizador; //en un futuro sera usuario
    private boolean esPartidoAbierto;
    private int minJugadores;
    private int maxJugadores;

    @ManyToMany
    private List<User> jugadoresInscriptos;
    private EstadoPartido estado;

    @ManyToMany
    private List<Equipo> equiposInscriptos;

    public Partido() {}

    public Partido(User organizador) {
        this.organizador = organizador;
        this.estado = EstadoPartido.PENDIENTE;
        this.jugadoresInscriptos = new ArrayList<>();
    }


    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }
    public void setHoraFin(LocalTime horaFin) {this.horaFin = horaFin;}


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

    public void setEquiposInscriptos(List<Equipo> equiposInscriptos) {this.equiposInscriptos = equiposInscriptos;}

    public List<Equipo> getEquiposInscriptos() {return equiposInscriptos;}

    public Long getId() {
        return id;
    }

    public Cancha getCancha() {
        return cancha;
    }

    public LocalDate getFecha() {
        return fecha;
    }
    public LocalTime getHoraInicio() {
        return horaInicio;
    }
    public LocalTime getHoraFin() {return horaFin;}

    public boolean isEsPartidoAbierto() {
        return esPartidoAbierto;
    }
    public int getMinJugadores() {
        return minJugadores;
    }
    public int getMaxJugadores() {
        return maxJugadores;
    }
    public EstadoPartido getEstado() {
        return estado;
    }
    public List<User> getJugadoresInscriptos() {
        return jugadoresInscriptos;
    }

    public void agregarJugador(User user) {
        if (this.jugadoresInscriptos == null) {
            this.jugadoresInscriptos = new ArrayList<>();
        }

        if (!this.jugadoresInscriptos.contains(user) && this.jugadoresInscriptos.size() < this.maxJugadores) {
            this.jugadoresInscriptos.add(user);
        }
    }

    public void setJugadoresInscriptos(ArrayList<User> arrayList) {
        if (this.jugadoresInscriptos == null) {
            this.jugadoresInscriptos = new ArrayList<User>();
        }
        this.jugadoresInscriptos.addAll(arrayList);
    }

    public User getOrganizador() {
        return organizador;
    }
    public void setEstado(EstadoPartido estado) {
        this.estado = estado;
    }
}


