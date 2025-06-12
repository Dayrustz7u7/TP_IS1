package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/partidos")
@Tag(name = "3 - Partidos")
public class PartidoRestController {

    private final PartidoService partidoService;
    private final UserRepository userRepository;

    @Autowired
    public PartidoRestController(PartidoService partidoService, UserRepository userRepository) {
        this.partidoService = partidoService;
        this.userRepository = userRepository;
    }

    // Crear partido desde JSON
    @PostMapping(value = "/crear", produces = "application/json")
    @Operation(summary = "Crear una reserva de partido abierto")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<PartidoResponseDTO> crearReserva(
            @Valid @RequestBody CrearPartidoRequestDTO partidoRequestDTO
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Optional<User> userOpt = userRepository.findByEmail(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User organizador = userOpt.get();

        CrearPartidoRequestDTO dtoConOrganizador = new CrearPartidoRequestDTO(
                partidoRequestDTO.canchaId(),
                partidoRequestDTO.fecha(),
                partidoRequestDTO.horaInicio(),
                partidoRequestDTO.horaFin(),
                partidoRequestDTO.minJugadores(),
                partidoRequestDTO.maxJugadores(),
                organizador.getId()
        );

        return partidoService.crearReserva(dtoConOrganizador)
                .map(partido -> ResponseEntity.status(HttpStatus.CREATED).body(new PartidoResponseDTO(partido)))
                .orElse(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
    }

    // Crear partido desde formulario (x-www-form-urlencoded)

    @PostMapping(value = "/crear", consumes = "application/x-www-form-urlencoded")
    public String crearPartidoDesdeFormulario(@Valid CrearPartidoRequestDTO requestDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) auth.getPrincipal();
        String email = userDetails.username();

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }

        User organizador = userOpt.get();
        CrearPartidoRequestDTO dtoConOrganizador = new CrearPartidoRequestDTO(
                requestDTO.canchaId(),
                requestDTO.fecha(),
                requestDTO.horaInicio(),
                requestDTO.horaFin(),
                requestDTO.minJugadores(),
                requestDTO.maxJugadores(),
                organizador.getId()
        );
        partidoService.crearReserva(dtoConOrganizador);
        return "listarPartidosAbiertos";
    }

    @PostMapping(value = "/crear-cerrado", consumes = "application/x-www-form-urlencoded")
    public String crearPartidoCerradoDesdeFormulario(@Valid CrearPartidoCerradoRequestDTO requestDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) auth.getPrincipal();
        String email = userDetails.username();

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }

        User organizador = userOpt.get();
        CrearPartidoCerradoRequestDTO dtoConOrganizador = new CrearPartidoCerradoRequestDTO(
                requestDTO.canchaId(),
                requestDTO.fecha(),
                requestDTO.horaInicio(),
                requestDTO.horaFin(),
                requestDTO.equipo1Id(),
                requestDTO.equipo2Id(),
                organizador.getId()
        );

        partidoService.crearPartidoCerrado(dtoConOrganizador);
        return "listarPartidosCerrados"; // Asegurate que esta vista exista
    }


    // Inscribirse a partido
    @PostMapping("/{partidoId}/inscribirse")
    @Operation(summary = "Inscribirse a un partido abierto")
    public ResponseEntity<String> inscribirse(
            @PathVariable Long partidoId,
            Authentication auth) {

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autenticado");
        }

        // Usamos el username/email del userDetails
        Optional<User> userOpt = userRepository.findByEmail(userDetails.username());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        boolean resultado = partidoService.inscribirseAPartido(partidoId, userOpt.get());

        if (resultado) {
            return ResponseEntity.ok("Inscripción exitosa");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No se pudo inscribir al usuario");
        }
    }

    // Darse de baja de un partido
    @DeleteMapping("/{partidoId}/baja-jugador")
    @Operation(summary = "Darse de baja de un partido")
    public ResponseEntity<String> darseDeBaja(
            @PathVariable Long partidoId,
            Authentication auth) {

        System.out.println("Intentando darse de baja del partido con ID: " + partidoId);
        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autenticado");
        }

        System.out.println("Buscando jugador con email: " + userDetails.username());
        Optional<User> userOpt = userRepository.findByEmail(userDetails.username());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }
        System.out.println("Se llama al Service para darse de baja del partido");
        boolean resultado = partidoService.darseDeBaja(partidoId, userOpt.get());

        System.out.println("Se llamo al Service para darse de baja del partido");
        if (resultado) {
            return ResponseEntity.ok("Baja exitosa");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No se pudo dar de baja al usuario");
        }
    }




    @GetMapping("/{id}/inscripto")
    public ResponseEntity<?> partidosInscriptos(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName(); // obtiene el username desde el token JWT

        boolean inscripto = partidoService.usuarioInscriptoEnPartido(id, username);

        Map<String, Boolean> response = new HashMap<>();
        response.put("inscripto", inscripto);
        return ResponseEntity.ok(response);
    }

    // Obtener partidos abiertos como JSON (para JS)
    @GetMapping("/abiertos")
    public List<PartidoAbiertoDTO> obtenerPartidosAbiertos() {
        return partidoService.obtenerPartidosConCupoDisponible()
                .stream()
                .map(PartidoAbiertoDTO::new)
                .collect(Collectors.toList());
    }

    // DashBoard para Administrador
    @GetMapping("/admin/dashboard-reservas")
    @Operation(summary = "Dashboard de reservas para el administrador")
    public ResponseEntity<List<ReservaDashboardDTO>> dashboardReservas() {
        List<Partido> partidos = partidoService.obtenerTodos();
        List<ReservaDashboardDTO> resultado = partidos.stream()
                .map(p -> new ReservaDashboardDTO(
                        p.getId(),
                        p.getCancha().getNombre(),
                        p.getFecha(),
                        p.getHoraInicio(),
                        p.getHoraFin(),
                        p.isEsPartidoAbierto(),
                        p.getEstado(),
                        p.getOrganizador().getUsername()
                )).toList();

        return ResponseEntity.ok(resultado);
    }
    @PatchMapping("/{partidoId}/cancelar")
    @Operation(summary = "Cancelar una reserva (solo administradores)")
    public ResponseEntity<String> cancelarReserva(
            @PathVariable Long partidoId,
            @Valid @RequestBody CancelacionReservaDTO cancelacionDTO,
            Authentication auth) {

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autenticado");
        }

        try {
            boolean cancelado = partidoService.cancelarReserva(partidoId, cancelacionDTO.getMotivo());

            if (cancelado) {
                return ResponseEntity.ok("Reserva cancelada exitosamente");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La reserva no puede ser cancelada");
            }
        } catch (ItemNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Reserva no encontrada");
        }
    }

    @GetMapping("/{partidoId}/puede-cancelar")
    @Operation(summary = "Verificar si una reserva puede ser cancelada")
    public ResponseEntity<Boolean> puedeCancelarReserva(@PathVariable Long partidoId) {
        boolean puedeCancelar = partidoService.puedeSerCancelado(partidoId);
        return ResponseEntity.ok(puedeCancelar);
    }
}

