package ar.uba.fi.ingsoft1.todo_template.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class ComentarioCancha {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String texto;
    private int puntaje;

    private String autor;

    private LocalDateTime fecha = LocalDateTime.now();

    @ManyToOne
    @JsonIgnore
    private Cancha cancha;

    public ComentarioCancha() {
        this.fecha = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }

    public Integer getPuntaje() {
        return puntaje;
    }

    public String getAutor(){
        return autor;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getTexto() {
        return texto;
    }

}
