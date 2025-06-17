package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Model.VerificationToken;
import ar.uba.fi.ingsoft1.todo_template.Repository.*;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.Service.UserService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
public class UserRestController {

    private final UserService userService;
    private final VerificationTokenRepository verificationTokenRepository;
    private final UserRepository userRepository;
    private final PartidoRepository partidoRepository;
    private final EquipoRepository equipoRepository;
    private final InvitacionRepository invitacionRepository;

    @Autowired
    public UserRestController(
            UserService userService,
            VerificationTokenRepository verificationTokenRepository,
            UserRepository userRepository,
            PartidoRepository partidoRepository,
            EquipoRepository equipoRepository,
            InvitacionRepository invitacionRepository
    ) {
        this.userService = userService;
        this.verificationTokenRepository = verificationTokenRepository;
        this.userRepository = userRepository;
        this.partidoRepository = partidoRepository;
        this.equipoRepository = equipoRepository;
        this.invitacionRepository = invitacionRepository;
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new user")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> signUp(@Valid @NonNull @RequestBody UserCreateDTO data) {
        try {
            return userService.createUser(data)
                    .map(token -> ResponseEntity.status(HttpStatus.CREATED).body(token))
                    .orElse(ResponseEntity.status(HttpStatus.CONFLICT).build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
    @PostMapping("/invitado")
    public ResponseEntity<?> registrarInvitado(@RequestBody @Valid UsuarioInvitadoDTO dto) {
        try {
            Optional<TokenDTO> token = userService.registrarInvitado(dto);
            return ResponseEntity.ok(token.get());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/verify")
    @Operation(summary = "Verify user account via email token")
    public ResponseEntity<String> verifyUser(@RequestParam("token") String token) {
        Optional<VerificationToken> optionalToken = verificationTokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            return ResponseEntity.badRequest().body("Token inválido.");
        }

        VerificationToken verificationToken = optionalToken.get();

        if (verificationToken.getExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("Token expirado.");
        }

        User user = verificationToken.getUser();
        user.setVerified(true);
        userRepository.save(user);

        verificationTokenRepository.delete(verificationToken); // Limpieza

        return ResponseEntity.ok("Cuenta verificada. Ya podés iniciar sesión.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO data) {
        var maybeToken = userService.loginUser(data);
        if (maybeToken.isPresent()) {
            return ResponseEntity.ok(maybeToken.get());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Usuario o contraseña incorrectos");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDTO> getProfile(Authentication auth) {
        System.out.println("auth = " + auth); // Verificación

        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username(); // esto es el email
            return userRepository.findByEmail(email)
                    .map(UserProfileDTO::new)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Transactional
    @GetMapping("/me/matches")
    public ResponseEntity<List<PartidoAbiertoDTO>> getMisPartidos(Authentication auth) {
        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username();
            return userRepository.findByEmail(email)
                    .map(user -> {
                        List<Partido> partidosDelUsuario = partidoRepository.findByJugadoresInscriptos(user);
                        List<PartidoAbiertoDTO> dtoList = partidosDelUsuario.stream()
                                .map(PartidoAbiertoDTO::new)
                                .toList();
                        return ResponseEntity.ok(dtoList);
                    })
                    .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Autowired
    private PartidoService partidoService;

    @PostMapping("/me/matches/{partidoId}/inscribirse")
    @Operation(summary = "Inscribirse a un partido")
    public ResponseEntity<String> inscribirseAPartido(@PathVariable Long partidoId, Authentication auth) {
        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username();

            Optional<User> maybeUser = userRepository.findByEmail(email);
            if (maybeUser.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

            User user = maybeUser.get();
            boolean exito = partidoService.inscribirseAPartido(partidoId, user);

            if (exito) {
                return ResponseEntity.ok("Inscripción exitosa");
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya estás inscripto o el partido está lleno");
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Transactional
    @GetMapping("/me/reservas")
    public ResponseEntity<List<PartidoReservaDTO>> obtenerReservasUsuario(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<User> userOpt = userRepository.findByEmail(userDetails.username());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        User user = userOpt.get();
        List<Partido> reservas = partidoRepository.findByOrganizador(user);

        List<PartidoReservaDTO> response = reservas.stream()
                .map(PartidoReservaDTO::new)
                .toList();

        System.out.println("API - Reservas del usuario: " + response.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me/equipos")
    public ResponseEntity<List<EquipoDTO>> obtenerMisEquipos(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (auth.getPrincipal() instanceof JwtUserDetails userDetails) {
            String email = userDetails.username(); // obtenemos el email
            return userRepository.findByEmail(email)
                    .map(user -> {
                        List<EquipoDTO> equipos = userService.obtenerEquiposDelUsuario(user.getId());
                        return ResponseEntity.ok(equipos);
                    })
                    .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/existe")
    public ResponseEntity<Map<String, Boolean>> usuarioExiste(@RequestParam String email) {
        boolean existe = userRepository.existsByEmail(email);
        return ResponseEntity.ok(Map.of("existe", existe));
    }

    @GetMapping("/es-admin")
    public ResponseEntity<Boolean> esAdmin(Authentication auth) {
        JwtUserDetails userDetails = (JwtUserDetails) auth.getPrincipal();
        User user = userRepository.findByEmail(userDetails.username())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return ResponseEntity.ok(user.getRole().equals("ADMIN"));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/solo-admin")
    public String adminOnlyEndpoint() {
        return "Este endpoint solo lo puede ver un admin";
    }

    @PutMapping("/{id}/rol")
    public ResponseEntity<?> cambiarRol(@PathVariable Long id, @RequestBody String nuevoRol) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        nuevoRol = nuevoRol.replace("\"", "").toUpperCase();

        User user = userOpt.get();
        System.out.println(nuevoRol);
        if (!nuevoRol.equals("ADMIN") && !nuevoRol.equals("USER")) {
            return ResponseEntity.badRequest().body("Rol inválido.");
        }

        user.setRole(nuevoRol);
        userRepository.save(user);
        return ResponseEntity.ok("Rol actualizado a " + nuevoRol);
    }
}

