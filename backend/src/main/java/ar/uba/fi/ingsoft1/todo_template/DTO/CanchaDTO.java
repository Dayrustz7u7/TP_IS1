package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;

public class CanchaDTO {

    private String nombre;
    private String zona;
    private String tipoCesped;
    private boolean techada;
    private String ubicacion;
    private String descripcion;
    private String fotoUrl;
    private boolean iluminacion;
    private Long id;

    private boolean activa;
    // Constructor vacío necesario para deserialización JSON
    public CanchaDTO() {}

    // Constructor que convierte desde la entidad
    public CanchaDTO(Cancha cancha) {
        this.nombre = cancha.getNombre();
        this.zona = cancha.getZona();
        this.tipoCesped = cancha.getTipoCesped();
        this.techada = cancha.isTechada();
        this.ubicacion = cancha.getUbicacion();
        this.descripcion = cancha.getDescripcion();
        this.fotoUrl = cancha.getFotoUrl();
        this.iluminacion = cancha.isIluminacion();
        this.id = cancha.getId();
        this.activa = cancha.isActiva();
    }

    // Getters y setters
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public String getTipoCesped() {
        return tipoCesped;
    }

    public void setTipoCesped(String tipoCesped) {
        this.tipoCesped = tipoCesped;
    }

    public boolean isTechada() {
        return techada;
    }

    public void setTechada(boolean techada) {
        this.techada = techada;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public boolean isIluminacion() {
        return iluminacion;
    }

    public void setIluminacion(boolean iluminacion) {
        this.iluminacion = iluminacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}

