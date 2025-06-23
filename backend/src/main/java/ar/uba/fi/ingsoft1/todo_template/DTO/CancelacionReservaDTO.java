package ar.uba.fi.ingsoft1.todo_template.DTO;

public class CancelacionReservaDTO {
    private String motivo;
    private String mensaje;

    public CancelacionReservaDTO() {}

    public CancelacionReservaDTO(String motivo, String mensaje) {
        this.motivo = motivo;
        this.mensaje = mensaje;
    }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}