package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.PartidoAbiertoDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.Service.UserService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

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
    private final EquipoRepository equipoRepository;

    public PartidoPreviewController(CanchaService canchaService, PartidoService partidoService, UserRepository userRepository, EquipoRepository equipoRepository) {
        this.canchaService = canchaService;
        this.partidoService = partidoService;
        this.userRepository = userRepository;
        this.equipoRepository = equipoRepository;
    }


    @GetMapping("/crear")
    public String mostrarFormularioCrearPartido(
            @RequestParam Long canchaId,
            @RequestParam String fecha,
            @RequestParam String horaInicio,
            @RequestParam String horaFin,
            @AuthenticationPrincipal JwtUserDetails userDetails,
            Model model) {

        // Buscar cancha
        Optional<Cancha> canchaOptional = canchaService.obtenerCanchaPorId(canchaId);
        if (canchaOptional.isEmpty()) {
            return "redirect:/error";
        }

        Cancha cancha = canchaOptional.get();

        // Obtener usuario autenticado
        Optional<User> usuarioOpt = userRepository.findByEmail(userDetails.username());
        if (usuarioOpt.isEmpty()) {
            return "redirect:/error"; // o mostrar un error más descriptivo
        }
        User usuario = usuarioOpt.get();

        // Obtener equipos del usuario
        List<Equipo> equipos = equipoRepository.findByMiembro(usuario);

        // Crear objeto Partido manual
        Partido partido = new Partido();
        partido.setCancha(cancha);
        partido.setFecha(LocalDate.parse(fecha));
        partido.setHoraInicio(LocalTime.parse(horaInicio));
        partido.setHoraFin(LocalTime.parse(horaFin));
        partido.setMaxCantidadJugadores(12);
        partido.setMinCantidadJugadores(8);
        partido.setJugadoresInscriptos(new ArrayList<>());

        //PartidoAbiertoDTO dto = new PartidoAbiertoDTO(partido);

        // Agregar atributos al modelo para el form
        model.addAttribute("partido", partido);
        model.addAttribute("canchaNombre", cancha.getNombre());
        model.addAttribute("fecha", partido.getFecha().toString());
        model.addAttribute("zona", cancha.getZona());
        model.addAttribute("horaInicio", partido.getHoraInicio());
        model.addAttribute("horaFin", partido.getHoraFin());
        model.addAttribute("canchaId", cancha.getId());
        model.addAttribute("equipos", equipos); // <- Esto es lo que importa

        return "crearPartido";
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
}
