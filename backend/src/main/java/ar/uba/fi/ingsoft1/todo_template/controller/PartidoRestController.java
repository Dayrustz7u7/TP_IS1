package ar.uba.fi.ingsoft1.todo_template.controller;
import ar.uba.fi.ingsoft1.todo_template.DTO.CrearPartidoRequestDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoResponseDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoAbiertoDTO;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/partidos")
@Tag(name = "3 - Partidos")
public class PartidoRestController {
    @Autowired
    private final PartidoService partidoService;
    @Autowired
    public PartidoRestController(PartidoService partidoService) {
        this.partidoService = partidoService;
    }

    @PostMapping(value = "/abiertos", produces = "application/json")
    @Operation(summary = "Crear un partido abierto")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<PartidoResponseDTO> crearPartidoAbierto(
            @Valid @NonNull @RequestBody CrearPartidoRequestDTO partidoRequestDTO
    ) throws MethodArgumentNotValidException {
        return partidoService.crearPartidoAbierto(partidoRequestDTO)
                .map(partido -> ResponseEntity.status(HttpStatus.CREATED).body(new PartidoResponseDTO(partido)))
                .orElse(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
    }

    @GetMapping(value = "/partidos_abiertos", produces = "application/json")
    @Operation(summary = "Buscar partidos abiertos")
    @ResponseStatus(HttpStatus.FOUND)
    public ResponseEntity<List<PartidoAbiertoDTO>> listarPartidosAbiertos(
            @RequestParam(required = false) String zona,
            @RequestParam(required = false) LocalDate fecha
    ) {
        return ResponseEntity.ok(partidoService.listarPartidosAbiertosConFiltros(zona, fecha));
    }

}
