package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;

import java.util.List;
import java.util.stream.Collectors;

public class EquipoDTO {
    private String nombre;
    private List<String> miembrosEmails;
    private Long id;
    private String logo;
    private String colorPrincipal;
    private String colorSecundario;
    private int nivel;
    private Long creador;

    public EquipoDTO() {}

    public EquipoDTO(Equipo equipo) {
        this.nombre = equipo.getNombre();
        this.id = equipo.getId();
        if (equipo.getMiembros() != null) {
            this.miembrosEmails = equipo.getMiembros().stream()
                    .map(User::getEmail)
                    .collect(Collectors.toList());
        }
        this.logo = equipo.getLogo();
        this.colorPrincipal = equipo.getColorPrincipal();
        this.colorSecundario = equipo.getColorSecundario();
        this.nivel = equipo.getNivel();
        this.creador = equipo.getCreador().getId();
    }

    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre;}
    public List<String> getMiembrosEmails() {return miembrosEmails;}
    public void setMiembrosEmails(List<String> miembrosEmails) {this.miembrosEmails = miembrosEmails;}
    public void setId(Long id) {this.id = id;}
    public Long getId() {return id;}
    public String getLogo() {return logo;}
    public void setLogo(String logo) {this.logo = logo;}
    public String getColorPrincipal() {return colorPrincipal;}
    public void setColorPrincipal(String colorPrincipal) {this.colorPrincipal = colorPrincipal;}
    public String getColorSecundario() {return colorSecundario;}
    public void setColorSecundario(String colorSecundario) {this.colorSecundario = colorSecundario;}
    public int getNivel() {return nivel;}
    public void setNivel(int nivel) {this.nivel = nivel;}
    public void setCreador(Long id) {this.creador = id;}
    public Long getCreador() {return creador;}
}
