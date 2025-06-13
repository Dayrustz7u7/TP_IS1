package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;

public class CanchaAdminDTO {
    private Long id;
    private String name;
    private String zone;
    private String location;
    private boolean active;
    private String reservationsStatus;

    public CanchaAdminDTO() {}

    public CanchaAdminDTO(Cancha cancha) {
        this.id = cancha.getId();
        this.name = cancha.getNombre();
        this.zone = cancha.getZona();
        this.location = cancha.getUbicacion();
        this.active = cancha.isActiva();
        this.reservationsStatus = "Verificando reservas...";
    }

    public CanchaAdminDTO(Cancha cancha, String reservationsStatus) {
        this.id = cancha.getId();
        this.name = cancha.getNombre();
        this.zone = cancha.getZona();
        this.location = cancha.getUbicacion();
        this.active = cancha.isActiva();
        this.reservationsStatus = reservationsStatus;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getReservationsStatus() { return reservationsStatus; }
    public void setReservationsStatus(String reservationsStatus) { this.reservationsStatus = reservationsStatus; }
}