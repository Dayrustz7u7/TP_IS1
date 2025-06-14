package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioUsuario;

public class ComentarioUsuarioDTO extends ComentarioDTOBase {

    public ComentarioUsuarioDTO(ComentarioUsuario comentario) {
        this.texto = comentario.getTexto();
        this.puntaje = comentario.getPuntaje();
        this.nombreUsuario = comentario.getAutor();
        this.fecha = comentario.getFecha().toString();
    }
}
