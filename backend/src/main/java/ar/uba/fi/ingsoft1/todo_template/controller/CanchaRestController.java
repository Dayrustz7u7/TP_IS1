package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaAdminDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EstadisticasOcupacionDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import ar.uba.fi.ingsoft1.todo_template.Service.EstadisticasService;
import ar.uba.fi.ingsoft1.todo_template.Service.HorarioService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/canchas")
@Tag(name = "4 - Canchas API")
public class CanchaRestController {

    @Autowired
    private CanchaService canchaService;

    @Autowired
    private CanchaRepository canchaRepository;

    @Autowired
    private HorarioService horarioService;

    @Autowired
    private PartidoRepository partidoRepository;

    @GetMapping(produces = "application/json")
    @Operation(summary = "Obtener listado de canchas con filtros")
    public ResponseEntity<List<CanchaDTO>> listarCanchas(
            @RequestParam(required = false) String zona,
            @RequestParam(required = false) String tipoCesped,
            @RequestParam(required = false) Boolean techada
    ) {
        List<CanchaDTO> canchas = canchaService.obtenerCanchasPorFiltros(zona, tipoCesped, techada)
                .stream()
                .map(CanchaDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(canchas);
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Obtener detalle de una cancha")
    public ResponseEntity<CanchaDTO> obtenerCancha(@PathVariable Long id) {
        return canchaService.obtenerCanchaPorId(id)
                .map(cancha -> ResponseEntity.ok(new CanchaDTO(cancha)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/{id}/horarios", produces = "application/json")
    @Operation(summary = "Obtener horarios disponibles de una cancha")
    public ResponseEntity<List<String>> obtenerHorariosDisponibles(
            @PathVariable Long id,
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        Optional<Cancha> canchaOpt = canchaRepository.findById(id);
        if (canchaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Cancha cancha = canchaOpt.get();

        List<String> todosHorarios = horarioService.generarHorariosDisponibles(cancha.getHoraApertura(), cancha.getHoraCierre());
        List<Partido> partidosDelDia = partidoRepository.findByCanchaAndFecha(cancha, fecha);
        List<String> horariosOcupados = partidosDelDia.stream()
                .map(partido -> partido.getHoraInicio().toString())
                .toList();

        List<String> horariosDisponibles = todosHorarios.stream()
                .filter(horario -> !horariosOcupados.contains(horario))
                .toList();

        return ResponseEntity.ok(horariosDisponibles);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping(value = "/admin/my-canchas", produces = "application/json")
    @Operation(summary = "Obtener canchas del administrador para el panel de gestión")
    public ResponseEntity<List<CanchaAdminDTO>> obtenerAdminCanchas(Authentication auth) {
        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username();

            List<CanchaAdminDTO> adminCanchas = canchaService.obtenerTodasLasCanchas()
                    .stream()
                    .map(cancha -> {
                        try {
                            String estadoReservas = canchaService.calcularEstadoReservas(cancha.getId());
                            return new CanchaAdminDTO(cancha, estadoReservas);
                        } catch (Exception e) {
                            // Fallback en caso de error
                            return new CanchaAdminDTO(cancha, "No se pudo calcular el estado");
                        }
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(adminCanchas);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    private String calcularEstadoReservas(Cancha cancha) {
        try {
            LocalDate hoy = LocalDate.now();
            LocalDate manana = hoy.plusDays(1);

            List<Partido> reservasHoy = partidoRepository.findByCanchaAndFecha(cancha, hoy);
            List<Partido> reservasManana = partidoRepository.findByCanchaAndFecha(cancha, manana);

            List<Partido> todasLasReservas = partidoRepository.findAll();
            long reservasFuturas = todasLasReservas.stream()
                    .filter(p -> p.getCancha().getId().equals(cancha.getId()))
                    .filter(p -> p.getFecha().isAfter(hoy.plusDays(1)))
                    .count();

            if (reservasHoy.size() > 0) {
                return String.format("Hoy: %d reservas", reservasHoy.size());
            } else if (reservasManana.size() > 0) {
                return String.format("Mañana: %d reservas", reservasManana.size());
            } else if (reservasFuturas > 0) {
                return String.format("%d reservas próximas", reservasFuturas);
            } else {
                return "Sin reservas próximas";
            }
        } catch (Exception e) {
            return "Estado no disponible";
        }
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping(consumes = "application/json", produces = "application/json")
    @Operation(summary = "Registrar nueva cancha (JSON)")
    public ResponseEntity<CanchaDTO> crearCancha(@RequestBody CanchaDTO canchaDTO) {
        Cancha cancha = new Cancha(
                canchaDTO.getNombre(),
                canchaDTO.getZona(),
                canchaDTO.getTipoCesped(),
                canchaDTO.isTechada(),
                canchaDTO.getUbicacion(),
                canchaDTO.getDescripcion(),
                canchaDTO.getFotoUrl(),
                canchaDTO.isIluminacion()
        );
        Cancha canchaGuardada = canchaRepository.save(cancha);
        return ResponseEntity.ok(new CanchaDTO(canchaGuardada));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping(value = "/{id}", consumes = "application/json", produces = "application/json")
    @Operation(summary = "Editar cancha existente")
    public ResponseEntity<?> editarCancha(
            @PathVariable Long id,
            @Valid @RequestBody CanchaDTO canchaDTO,
            Authentication auth) {

        try {
            if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
                Cancha canchaEditada = canchaService.editarCancha(id, canchaDTO);
                return ResponseEntity.ok(new CanchaDTO(canchaEditada));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (ItemNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (CanchaEditException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping(value = "/{id}/estado", produces = "application/json")
    @Operation(summary = "Cambiar estado activa/inactiva de cancha")
    public ResponseEntity<?> cambiarEstadoCancha(
            @PathVariable Long id,
            @RequestParam boolean activa,
            Authentication auth) {

        try {
            if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
                Cancha cancha = canchaService.cambiarEstadoCancha(id, activa);
                return ResponseEntity.ok(new CanchaDTO(cancha));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (ItemNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (CanchaEditException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Autowired
    private EstadisticasService estadisticasService;

    @GetMapping(value = "/estadisticas/ocupacion", produces = "application/json")
    @Operation(summary = "Obtener estadísticas de ocupación por fecha")
    public ResponseEntity<List<EstadisticasOcupacionDTO>> obtenerEstadisticasOcupacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Authentication auth) {

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<EstadisticasOcupacionDTO> estadisticas = estadisticasService.obtenerEstadisticasPorFecha(fecha);
        return ResponseEntity.ok(estadisticas);
    }

    @GetMapping(value = "/estadisticas/ocupacion-rango", produces = "application/json")
    @Operation(summary = "Obtener estadísticas de ocupación por rango de fechas")
    public ResponseEntity<List<EstadisticasOcupacionDTO>> obtenerEstadisticasOcupacionRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Authentication auth) {

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (fechaInicio.isAfter(fechaFin)) {
            return ResponseEntity.badRequest().build();
        }

        List<EstadisticasOcupacionDTO> estadisticas = estadisticasService
                .obtenerEstadisticasPorRangoFechas(fechaInicio, fechaFin);
        return ResponseEntity.ok(estadisticas);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/borrar/{id}")
    public ResponseEntity<Void> eliminarCancha(@PathVariable Long id, Authentication auth)
            throws ItemNotFoundException, CanchaEditException {
        canchaService.eliminarCancha(id);
        return ResponseEntity.noContent().build();
    }
}