package ar.uba.fi.ingsoft1.todo_template.DTO;

import jakarta.validation.constraints.NotNull;

public record CrearPartidoCerradoRequestDTO(
        @NotNull Long canchaId,
        @NotNull String fecha,        // "YYYY-MM-DD"
        @NotNull String horaInicio,   // "HH:mm"
        @NotNull String horaFin,
        @NotNull Long equipo1Id,
        @NotNull String equipo2Nombre,
        Long organizadorId
) {}
