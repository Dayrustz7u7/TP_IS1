package ar.uba.fi.ingsoft1.todo_template.Model;


import jakarta.persistence.Entity;

@Entity
public class Cancha {
    private Long id;
    private String nombre;
    private String zona;
    private String tipoCesped;
    private boolean techada;
    private String ubicacion;
}
