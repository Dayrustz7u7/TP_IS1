package ar.uba.fi.ingsoft1.todo_template.DTO;

import java.time.LocalDate;

public class EstadisticasOcupacionDTO {
    private Long canchaId;
    private String canchaNombre;
    private LocalDate fecha;
    private int totalSlots;
    private int slotsOcupados;
    private double porcentajeOcupacion;
    private int reservasConfirmadas;
    private int reservasPendientes;
    private int reservasCanceladas;

    public EstadisticasOcupacionDTO() {}

    public EstadisticasOcupacionDTO(Long canchaId, String canchaNombre, LocalDate fecha,
                                    int totalSlots, int slotsOcupados, int reservasConfirmadas,
                                    int reservasPendientes, int reservasCanceladas) {
        this.canchaId = canchaId;
        this.canchaNombre = canchaNombre;
        this.fecha = fecha;
        this.totalSlots = totalSlots;
        this.slotsOcupados = slotsOcupados;
        this.porcentajeOcupacion = totalSlots > 0 ? (double) slotsOcupados / totalSlots * 100 : 0;
        this.reservasConfirmadas = reservasConfirmadas;
        this.reservasPendientes = reservasPendientes;
        this.reservasCanceladas = reservasCanceladas;
    }

    public Long getCanchaId() { return canchaId; }
    public void setCanchaId(Long canchaId) { this.canchaId = canchaId; }
    public String getCanchaNombre() { return canchaNombre; }
    public void setCanchaNombre(String canchaNombre) { this.canchaNombre = canchaNombre; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public int getTotalSlots() { return totalSlots; }
    public void setTotalSlots(int totalSlots) { this.totalSlots = totalSlots; }
    public int getSlotsOcupados() { return slotsOcupados; }
    public void setSlotsOcupados(int slotsOcupados) { this.slotsOcupados = slotsOcupados; }
    public double getPorcentajeOcupacion() { return porcentajeOcupacion; }
    public void setPorcentajeOcupacion(double porcentajeOcupacion) { this.porcentajeOcupacion = porcentajeOcupacion; }
    public int getReservasConfirmadas() { return reservasConfirmadas; }
    public void setReservasConfirmadas(int reservasConfirmadas) { this.reservasConfirmadas = reservasConfirmadas; }
    public int getReservasPendientes() { return reservasPendientes; }
    public void setReservasPendientes(int reservasPendientes) { this.reservasPendientes = reservasPendientes; }
    public int getReservasCanceladas() { return reservasCanceladas; }
    public void setReservasCanceladas(int reservasCanceladas) { this.reservasCanceladas = reservasCanceladas; }
}