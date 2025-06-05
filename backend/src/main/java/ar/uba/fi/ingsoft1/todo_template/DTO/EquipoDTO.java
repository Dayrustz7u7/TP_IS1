package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/*
public class EquipoDTO {
    private String nombre;
    private List<String> miembrosUsernames;
    private Cancha cancha;
    //private User dueño;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int id;

    // Constructor vacío necesario para deserialización JSON
    public EquipoDTO() {}

    // Constructor que convierte desde la entidad
    public EquipoDTO(Equipo equipo) {
        this.nombre = equipo.getNombre();
        this.cancha = equipo.getCancha();
        //this.dueño = Optional.ofNullable(equipo.getDueño());
        this.id = equipo.getId();

        if (equipo.getMiembros() != null) {
            this.miembrosUsernames = equipo.getMiembros().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toList());
        }
    }

    // Getters y setters
    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre;}

    public List<String> getMiembrosUsernames() {return miembrosUsernames;}
    public void setMiembrosUsernames(List<String> miembrosUsernames) {this.miembrosUsernames = miembrosUsernames;}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}*/
public class EquipoDTO {
    private String nombre;
    private List<String> miembrosUsernames;

    // Constructor vacío necesario para deserialización JSON
    public EquipoDTO() {}

    // Constructor que convierte desde la entidad
    public void EquipoDTOCreate(Equipo equipo) {
        this.nombre = equipo.getNombre();
        if (equipo.getMiembros() != null) {
            this.miembrosUsernames = equipo.getMiembros().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toList());
        }
    }
    // Getters y setters
    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre;}
    public List<String> getMiembrosUsernames() {return miembrosUsernames;}
    public void setMiembrosUsernames(List<String> miembrosUsernames) {this.miembrosUsernames = miembrosUsernames;}
}



