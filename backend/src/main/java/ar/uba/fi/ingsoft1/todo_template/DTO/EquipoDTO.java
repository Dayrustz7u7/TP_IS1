package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;

import java.util.List;
import java.util.stream.Collectors;

public class EquipoDTO {
    private String nombre;
    private List<String> miembrosUsernames;

    public EquipoDTO() {}

    public void EquipoDTOCreate(Equipo equipo) {
        this.nombre = equipo.getNombre();
        if (equipo.getMiembros() != null) {
            this.miembrosUsernames = equipo.getMiembros().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toList());
        }
    }

    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre;}
    public List<String> getMiembrosUsernames() {return miembrosUsernames;}
    public void setMiembrosUsernames(List<String> miembrosUsernames) {this.miembrosUsernames = miembrosUsernames;}
}



