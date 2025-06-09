package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaAdminDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import ar.uba.fi.ingsoft1.todo_template.Service.HorarioService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import jakarta.validation.Valid;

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
    public ResponseEntity<List<String>> obtenerHorariosDisponibles(@PathVariable Long id) {
        Optional<Cancha> canchaOpt = canchaRepository.findById(id);
        if (canchaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Cancha cancha = canchaOpt.get();

        LocalTime inicio = cancha.getHoraApertura();
        LocalTime fin = cancha.getHoraCierre();

        List<String> horarios = horarioService.generarHorariosDisponibles(inicio, fin);
        System.out.println("Los horarios son: " + horarios);
        return ResponseEntity.ok(horarios);

    }

    @GetMapping(value = "/admin/my-canchas", produces = "application/json")
    @Operation(summary = "Get admin canchas for management panel")
    public ResponseEntity<List<CanchaAdminDTO>> getMyAdminCanchas(Authentication auth) {
        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username();

            List<CanchaAdminDTO> adminCanchas = canchaService.obtenerTodasLasCanchas()
                    .stream()
                    .map(CanchaAdminDTO::new)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(adminCanchas);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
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
}

