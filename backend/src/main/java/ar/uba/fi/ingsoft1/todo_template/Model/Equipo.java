package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.*;
import java.util.List;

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
    private List<User> miembros;

    @Column
    private String logo;

    @Column
    private String colorPrincipal;

    @Column
    private String colorSecundario;

    @Column
    private int nivel;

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

    public List<User> getMiembros() {return miembros;}
    public void setMiembros(List<User> miembros) {this.miembros = miembros;}

    public User getCreador(){return creador;}
    public void setCreador(User creador){this.creador = creador;}
    public String getLogo(){return this.logo;}
    public void setLogo(String logo){this.logo = logo;}
    public String getColorPrincipal(){return this.colorPrincipal;}
    public void setColorPrincipal(String colorPrincipal){this.colorPrincipal = colorPrincipal;}
    public String getColorSecundario(){return this.colorSecundario;}
    public void setColorSecundario(String colorSecundario){this.colorSecundario = colorSecundario;}
    public int getNivel(){return this.nivel;}
    public void setNivel(int nivel){this.nivel = nivel;}
    public void agregarMiembro(User user) {
        if (!miembros.contains(user)) {
            miembros.add(user);
        }
    }
    public void eliminarMiembro(User user) {
        miembros.remove(user);
    }
}
