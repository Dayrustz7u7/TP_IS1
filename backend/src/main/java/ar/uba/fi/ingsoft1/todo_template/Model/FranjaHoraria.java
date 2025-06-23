package ar.uba.fi.ingsoft1.todo_template.Model;

import java.time.Duration;
import java.time.LocalTime;

// O podés hacerlo como un record si usás Java 16+
public class FranjaHoraria {
    private LocalTime desde;
    private LocalTime hasta;
    private Duration intervalo;

    public FranjaHoraria(LocalTime desde, LocalTime hasta, Duration intervalo) {
        this.desde = desde;
        this.hasta = hasta;
        this.intervalo = intervalo;
    }

    public LocalTime getDesde() { return desde; }
    public LocalTime getHasta() { return hasta; }
    public Duration getIntervalo() { return intervalo; }
}
