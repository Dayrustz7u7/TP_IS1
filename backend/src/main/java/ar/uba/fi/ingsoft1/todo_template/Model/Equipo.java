package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
@Entity
public class Equipo {
    private String nombre;
    //@OneToMany(mappedBy = "equipo", cascade = {}, orphanRemoval = false)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "equipo_miembro",
            joinColumns = @JoinColumn(name = "equipo_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> miembros = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "cancha")
    private Cancha cancha;
    //@ManyToOne
    //@JoinColumn(name = "dueño_id")
    //private User dueño;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    //TODO hacer que el dueño del grupo sea el que puede modificarlo

    public Equipo(String nombre) {
        this.nombre = nombre;
        //this.dueño = dueño;
    }

    public Equipo() {}

    public String getNombre() {return nombre;}

    public void setNombre(String nombre) {this.nombre = nombre;}

    public List<User> obtenerMiembros() {return miembros;}

    public void agregarMiembro(User user) {this.miembros.add(user);}

    public void eliminarMiembro(User user) {this.miembros.remove(user);}

    public Cancha getCancha() {return cancha;}

    public void setCancha(Cancha cancha) {this.cancha = cancha;}

    //public User getDueño() {return dueño;}

    //public void setDueño(String nombreDueño) {this.dueño = (User) miembros.stream().filter(usuario -> Objects.equals(usuario.getUsername(), nombreDueño));}

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setMiembros(List<User> miembros) {this.miembros = miembros;}

    public List<User> getMiembros() {return miembros;}
}*/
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
    @JoinColumn(name = "dueño_id")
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

