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


    public String getZona(){
        return zona;
    }

}
