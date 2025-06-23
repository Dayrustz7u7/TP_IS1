package ar.uba.fi.ingsoft1.todo_template.DTO;

public abstract class ComentarioDTOBase {
    protected String texto;
    protected Integer puntaje;
    protected String nombreUsuario;
    protected String fecha;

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
