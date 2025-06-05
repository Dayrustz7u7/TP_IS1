package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;

    @ManyToMany
    @JoinTable(
            name = "equipo_miembro",
            joinColumns = @JoinColumn(name = "equipo_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> miembros = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "creador_id")
    private User creador;


    // Getters y setters
    public Equipo(String nombre) {this.nombre = nombre;}

    public Equipo() {}

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {return nombre;}

    public void setNombre(String nombre) {this.nombre = nombre;}

    public Set<User> getMiembros() {return miembros;}
    public void setMiembros(Set<User> miembros) {this.miembros = miembros;}

    public User getCreador(){return creador;}
    public void setCreador(User creador){this.creador = creador;}
}

