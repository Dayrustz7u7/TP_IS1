package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;

import java.util.stream.Collectors;

public class EquipoMapper {
    public static EquipoDTO toDTO(Equipo equipo) {
        EquipoDTO dto = new EquipoDTO();
        dto.setId(equipo.getId());
        dto.setNombre(equipo.getNombre());
        dto.setLogo(equipo.getLogo());
        dto.setColorPrincipal(equipo.getColorPrincipal());
        dto.setColorSecundario(equipo.getColorSecundario());
        dto.setNivel(equipo.getNivel());
        dto.setMiembrosUsernames(
                equipo.getMiembros().stream()
                        .map(User::getUsername)
                        .collect(Collectors.toList())
        );
        return dto;
    }
}
