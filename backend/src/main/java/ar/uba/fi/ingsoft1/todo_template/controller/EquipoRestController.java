package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.EquipoService;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.Service.UserService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoMapper;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/equipos")
public class EquipoRestController {

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private final EquipoMapper EquipoMapper = new EquipoMapper();
    @Autowired
    private EquipoRepository equipoRepository;
    @Autowired
    private PartidoRepository partidoRepository;
    @Autowired
    private PartidoService partidoService;

    @PostMapping("/login")
    public ResponseEntity<?> crearEquipo(@RequestBody EquipoDTO request, Authentication auth) {
        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username();

            Optional<User> maybeUser = userRepository.findByEmail(email);
            System.out.println("El mail es : " + email);
            if (maybeUser.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

            try {
                EquipoDTOResponse response = equipoService.crearEquipo(request, maybeUser.get());
                return ResponseEntity.ok(response);
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().body(ex.getMessage());
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipo(@PathVariable Long id) {
        Optional<Equipo> optionalEquipo = equipoRepository.findById(id);

        if (!optionalEquipo.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Equipo equipo = optionalEquipo.get();
        System.out.println("Equipo: "+equipo);
        List<Partido> partidosConEquipo = partidoRepository.findAll().stream()
                .filter(p -> p.getEquiposInscriptos().stream()
                        .anyMatch(e -> e.getId().equals(equipo.getId())))
                .toList();

        System.out.println("Tamaño:" + partidosConEquipo.size());

        List<Partido> partidosConEquipoConfirmados = partidosConEquipo.stream().filter(p -> (p.getEstado() == EstadoPartido.CONFIRMADO ||  p.getEstado() == EstadoPartido.PENDIENTE)).toList();
        System.out.println("Tamaño:" + partidosConEquipoConfirmados.size());
        System.out.println(equipo.getNombre());
        if (!partidosConEquipoConfirmados.isEmpty()) {
            System.out.println("No se puede eliminar el equipo porque está inscripto en partidos confirmados.");
            return ResponseEntity.status(409).build();
        }

        partidoService.eliminarPartidos(partidosConEquipo);
        equipoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipoDTO> obtenerEquipo(@PathVariable Long id) {
        Optional<Equipo> equipo = equipoService.findByIdWithMiembros(id);

        if (equipo.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        EquipoDTO dto = EquipoMapper.toDTO(equipo.get());
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editarEquipo(@PathVariable Long id, @RequestBody EquipoDTO dto) {
        Optional<Equipo> equipoOptional = equipoService.findByIdWithMiembros(id);

        if (equipoOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Equipo equipo = equipoOptional.get();

        System.out.println(equipo);

        equipo.setNombre(dto.getNombre());
        equipo.setLogo(dto.getLogo());
        equipo.setColorPrincipal(dto.getColorPrincipal());
        equipo.setColorSecundario(dto.getColorSecundario());
        equipo.setNivel(dto.getNivel());

        List<User> nuevosMiembros = dto.getMiembrosEmails().stream()
                .map(email -> userService.findByEmail(email).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        equipo.getMiembros().clear();
        nuevosMiembros.forEach(equipo::agregarMiembro);

        equipoService.save(equipo);

        return ResponseEntity.ok("Equipo actualizado");
    }
}