package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.EquipoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/*
@RestController
@RequestMapping("/equipos")
@Tag(name = "5 - Equipo")
public class EquipoRestController {

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private EquipoRepository equipoRepository;

    public EquipoRestController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo equipo")
    public ResponseEntity<EquipoDTO> crearEquipo(@RequestBody EquipoDTO dto) {
        EquipoDTO nuevoEquipo = equipoService.crearEquipo(dto);
        if (nuevoEquipo.getMiembrosUsernames() == null || nuevoEquipo.getMiembrosUsernames().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo debe tener al menos un miembro.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEquipo);
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Obtener equipo por id")
    public ResponseEntity<EquipoDTO> obtenerEquipo(@PathVariable Long id) {
        return EquipoService.obtenerEquipoPorId(id)
                .map(cancha -> ResponseEntity.ok(new EquipoDTO(cancha)))
                .orElse(ResponseEntity.notFound().build());
    }
}*/
@RestController
@RequestMapping("/equipos")
public class EquipoRestController {

    @Autowired
    private EquipoService equipoService;

    @PostMapping
    public ResponseEntity<?> crearEquipo(@RequestBody EquipoDTO request) {
        try {
            EquipoDTOResponse response = equipoService.crearEquipo(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}

