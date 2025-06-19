package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.JugadorDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoAbiertoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoCerradoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.UserProfileDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.*;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/partidos")
public class PartidoPreviewController {

    private final CanchaService canchaService;
    private final PartidoService partidoService;
    private final UserRepository userRepository;
    private final PartidoRepository partidoRepository;

    public PartidoPreviewController(CanchaService canchaService, PartidoService partidoService, UserRepository userRepository, PartidoRepository partidoRepository) {
        this.canchaService = canchaService;
        this.partidoService = partidoService;
        this.userRepository = userRepository;
        this.partidoRepository = partidoRepository;
    }


    @GetMapping("/crear")
    public String mostrarFormularioCrearPartido(
            @RequestParam Long canchaId,
            @RequestParam String fecha,
            @RequestParam String horaInicio,
            @RequestParam String horaFin,
            Model model) {

        // Buscar cancha
        Optional<Cancha> canchaOptional = canchaService.obtenerCanchaPorId(canchaId);
        if (canchaOptional.isEmpty()) {
            return "redirect:/error"; // o mostrar un mensaje
        }

        Cancha cancha = canchaOptional.get();

        // Crear objeto Partido manual
        Partido partido = new Partido();
        partido.setCancha(cancha);
        partido.setFecha(LocalDate.parse(fecha));
        partido.setHoraInicio(LocalTime.parse(horaInicio));
        partido.setHoraFin(LocalTime.parse(horaFin));
        partido.setMaxCantidadJugadores(12);
        partido.setMinCantidadJugadores(8);
        partido.setJugadoresInscriptos(new ArrayList<User>());
        partido.setEquiposInscriptos(new ArrayList<Equipo>());
        partido.setEstado(EstadoPartido.PENDIENTE);

        // Usar el constructor del DTO que ya tenés
        PartidoAbiertoDTO dto = new PartidoAbiertoDTO(partido);

        model.addAttribute("partido", dto);
        model.addAttribute("canchaNombre", cancha.getNombre());
        model.addAttribute("fecha", partido.getFecha().toString());
        model.addAttribute("zona", cancha.getZona());
        model.addAttribute("horaInicio", partido.getHoraInicio());
        model.addAttribute("horaFin", partido.getHoraFin());
        model.addAttribute("canchaId", cancha.getId());

        return "crearPartido"; // el nombre del .html de Thymeleaf
    }

    @GetMapping("/crear-cerrado")
    public String mostrarFormularioCrearPartidoCerrado(
            @RequestParam Long canchaId,
            @RequestParam String fecha,
            @RequestParam String horaInicio,
            @RequestParam String horaFin,
            Model model,
            @AuthenticationPrincipal JwtUserDetails userDetails) {

        Optional<Cancha> canchaOptional = canchaService.obtenerCanchaPorId(canchaId);
        if (canchaOptional.isEmpty()) {
            return "redirect:/error";
        }

        Cancha cancha = canchaOptional.get();

        // Crear objeto Partido manual, como en abierto
        Partido partido = new Partido();
        partido.setCancha(cancha);
        partido.setFecha(LocalDate.parse(fecha));
        partido.setHoraInicio(LocalTime.parse(horaInicio));
        partido.setHoraFin(LocalTime.parse(horaFin));
        partido.setEquiposInscriptos(new ArrayList<>()); // vacíos todavía
        partido.setEstado(EstadoPartido.PENDIENTE);

        PartidoCerradoDTO dto = new PartidoCerradoDTO(partido);

        model.addAttribute("partido", dto);
        model.addAttribute("canchaNombre", cancha.getNombre());
        model.addAttribute("fecha", partido.getFecha().toString());
        model.addAttribute("zona", cancha.getZona());
        model.addAttribute("horaInicio", partido.getHoraInicio());
        model.addAttribute("horaFin", partido.getHoraFin());
        model.addAttribute("canchaId", cancha.getId());

        // También podrías mostrar los equipos disponibles para selección
        String email = userDetails.username();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            List<Equipo> equiposDelUsuario = partidoService.obtenerEquiposDelUsuario(userOpt.get());
            model.addAttribute("equiposDisponibles", equiposDelUsuario);
        } else {
            model.addAttribute("equiposDisponibles", List.of());
        }

        return "crearPartidoCerrado"; // HTML distinto al abierto
    }

    @GetMapping("/listar_abiertos")
    public String mostrarPartidosAbiertos(Model model) {
        List<PartidoAbiertoDTO> partidos = partidoService.obtenerPartidosAbiertos();
        System.out.println("Partidos abiertos encontrados: " + partidos.size());
        model.addAttribute("partidos", partidos);
        return "listarPartidosAbiertos";
    }

    // Para la API fetch
    @GetMapping("/buscar_abiertos")
    @ResponseBody
    public List<PartidoAbiertoDTO> buscarPartidosAbiertos() {
        List<Partido> partidos = partidoService.obtenerPartidosConCupoDisponible();
        System.out.println("API - Partidos abiertos encontrados: " + partidos.size());
        // Convertir a DTO para no exponer entidades directamente
        return partidos.stream().map(PartidoAbiertoDTO::new).toList();
    }

    @GetMapping("/usuario_reservas")
    @Operation(summary = "Obtener reservas del usuario autenticado")
    @ResponseBody
    public ResponseEntity<List<PartidoAbiertoDTO>> obtenerReservasUsuario(@AuthenticationPrincipal JwtUserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = userDetails.username();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        User user = userOpt.get();
        List<Partido> partidos = partidoService.obtenerPartidosConCupoDisponible();
        List<Partido> reservas = partidoService.partidosUsuarioInscripto(user, partidos);
        List<PartidoAbiertoDTO> response = reservas.stream()
                .map(PartidoAbiertoDTO::new)
                .collect(Collectors.toList());

        System.out.println("API - Cantidad de reservas del usuario: " + response.size());
        return ResponseEntity.ok(response);
    }

    // API JSON
    @GetMapping("/buscar_cerrados")
    @ResponseBody
    public List<PartidoCerradoDTO> buscarPartidosCerrados() {
        List<PartidoCerradoDTO> partidos = partidoService.obtenerPartidosCerrados();
        System.out.println("API - Partidos cerrados encontrados: " + partidos.size());
        return partidos;
    }

    // Vista Thymeleaf
    @GetMapping("/listar_cerrados")
    public String mostrarPartidosCerrados(Model model) {
        List<PartidoCerradoDTO> partidos = partidoService.obtenerPartidosCerrados();
        System.out.println("Partidos cerrados encontrados: " + partidos.size());
        model.addAttribute("partidos", partidos);
        return "listarPartidosCerrados";
    }

    @Transactional
    @GetMapping("/{id}/jugadores")
    public ResponseEntity<List<JugadorDTO>> obtenerJugadoresDelPartido(@PathVariable Long id) {
        Optional<Partido> partidoOpt = partidoRepository.findById(id);
        if (partidoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Partido partido = partidoOpt.get();
        List<User> jugadores = partido.getJugadoresInscriptos();

        List<JugadorDTO> jugadoresDTO = jugadores.stream()
                .map(jugador -> {
                    int cantidad = partidoRepository.findByEstadoAndByJugador(jugador,EstadoPartido.FINALIZADO).size();
                    return new JugadorDTO(jugador, cantidad);
                })
                .toList();

        return ResponseEntity.ok(jugadoresDTO);
    }




}
