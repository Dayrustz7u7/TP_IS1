package ar.uba.fi.ingsoft1.todo_template.DTO;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CrearPartidoRequestDTO(@NotNull Long canchaId,
                                      @NotNull String fecha, // formato "YYYY-MM-DD"
                                      @NotNull String horaInicio, // formato "HH:mm"
                                      @NotNull String horaFin,
                                      @NotNull Integer minJugadores,
                                      @NotNull Integer maxJugadores,
                                      Long organizadorId,
                                      String tipoPartido, // "ABIERTO" o "CERRADO"
                                      Long equipo1Id,
                                      Long equipo2Id
) {}

