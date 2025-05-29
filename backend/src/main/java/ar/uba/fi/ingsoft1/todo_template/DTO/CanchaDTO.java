package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;

public class CanchaDTO {
    public Long id;
    public String nombre;
    public String zona;
    public String tipoCesped;
    public boolean techada;
    public String ubicacion;
    public String descripcion;
    public String fotoUrl;
    public boolean iluminacion;

    public CanchaDTO(Cancha cancha) {
        this.id = cancha.getId();
        this.nombre = cancha.getNombre();
        this.zona = cancha.getZona();
        this.tipoCesped = cancha.getTipoCesped();
        this.techada = cancha.isTechada();
        this.ubicacion = cancha.getUbicacion();
        this.descripcion = cancha.getDescripcion();
        this.fotoUrl = cancha.getFotoUrl();
        this.iluminacion = cancha.isIluminacion();
    }

}