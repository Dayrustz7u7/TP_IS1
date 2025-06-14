package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Comentario;

import java.time.LocalDateTime;

public class ComentarioDTO {
    private String texto;
    private Integer puntaje;
    private String nombreUsuario;
    private String fecha;

    // Constructor vacío (obligatorio para Jackson)
    public ComentarioDTO() {}

    // Constructor por conveniencia
    public ComentarioDTO(Comentario comentario) {
        this.texto = comentario.getComentario();
        this.puntaje = comentario.getPuntaje();
        this.nombreUsuario = comentario.getAutor();
        this.fecha = comentario.getFecha().toString();
    }

    // Getters
    public String getTexto() {
        return texto;
    }

    public Integer getPuntaje() {
        return puntaje;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getFecha() {
        return fecha;
    }
}

