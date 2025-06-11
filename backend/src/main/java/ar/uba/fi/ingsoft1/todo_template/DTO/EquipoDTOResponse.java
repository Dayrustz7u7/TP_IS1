package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;

import java.util.List;

public class EquipoDTOResponse {
    private Long id;
    private String nombre;
    private List<String> miembrosUsernames;

    public EquipoDTOResponse(Equipo equipo) {
        this.id = equipo.getId();
        this.nombre = equipo.getNombre();
        this.miembrosUsernames = equipo.getMiembros()
                .stream()
                .map(User::getUsername)
                .toList();
    }

    // Getters
    public Long getId() {return id;}
    public String getNombre() {return nombre;}
    public List<String> getMiembrosUsernames() {return miembrosUsernames;}
}
