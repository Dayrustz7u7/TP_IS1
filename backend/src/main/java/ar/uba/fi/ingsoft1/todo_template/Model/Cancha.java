package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Cancha {
    @Id
    @GeneratedValue
    private Long id;
    private String nombre;
    private String zona;
    private String tipoCesped;
    private boolean techada;
    private String ubicacion;
    private String descripcion;
    private String fotoUrl;
    private boolean iluminacion;
    private boolean activa = true;


    public Cancha() {}

    public Cancha(String nombre, String zona, String tipoCesped, boolean techada, String ubicacion, String descripcion, String fotoUrl, boolean iluminacion) {
        this.nombre = nombre;
        this.zona = zona;
        this.tipoCesped = tipoCesped;
        this.techada = techada;
        this.ubicacion = ubicacion;
        this.descripcion = descripcion;
        this.fotoUrl = fotoUrl;
        this.iluminacion = iluminacion;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getZona() { return zona; }
    public String getTipoCesped() { return tipoCesped; }
    public boolean isTechada() { return techada; }
    public String getUbicacion() { return ubicacion; }
    public String getDescripcion() { return descripcion; }
    public String getFotoUrl() { return fotoUrl; }
    public boolean isIluminacion() { return iluminacion; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setZona(String zona) { this.zona = zona; }
    public void setTipoCesped(String tipoCesped) { this.tipoCesped = tipoCesped; }
    public void setTechada(boolean techada) { this.techada = techada; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    public void setIluminacion(boolean iluminacion) { this.iluminacion = iluminacion; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
