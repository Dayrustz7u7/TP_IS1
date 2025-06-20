// ComentarioCanchaDTO.java
package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioCancha;

public class ComentarioCanchaDTO extends ComentarioDTOBase {
    public ComentarioCanchaDTO(ComentarioCancha comentario) {
        this.texto = comentario.getTexto();
        this.puntaje = comentario.getPuntaje();
        this.nombreUsuario = comentario.getAutor();
        this.fecha = comentario.getFecha().toString();
    }
}
