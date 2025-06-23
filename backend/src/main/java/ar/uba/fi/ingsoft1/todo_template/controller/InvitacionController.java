package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.Model.Invitacion;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.InvitacionRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.EmailService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api") // o el prefijo que uses
public class InvitacionController {

    private final PartidoRepository partidoRepository;
    private final UserRepository userRepository;
    private final InvitacionRepository invitacionRepository;
    private final EmailService emailService;

    @Autowired
    public InvitacionController(PartidoRepository partidoRepository,
                                UserRepository userRepository,
                                InvitacionRepository invitacionRepository,
                                EmailService emailService) {
        this.partidoRepository = partidoRepository;
        this.userRepository = userRepository;
        this.invitacionRepository = invitacionRepository;
        this.emailService = emailService;
    }

    @PostMapping("/partidos/{id}/invitar")
    public ResponseEntity<String> invitarAUsuariosNoRegistrados(
            @PathVariable Long id,
            @RequestParam String emailInvitado,
            Authentication auth) {

        if (!(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<User> remitente = userRepository.findByEmail(userDetails.username());
        Optional<Partido> partido = partidoRepository.findById(id);

        if (remitente.isEmpty() || partido.isEmpty()) {
            return ResponseEntity.badRequest().body("Datos inválidos.");
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime expiracion = LocalDateTime.now().plusDays(3); // Cambiar aqui si es necesario

        Invitacion invitacion = new Invitacion();
        invitacion.setToken(token);
        invitacion.setFechaExpiracion(expiracion);
        invitacion.setPartido(partido.get());
        invitacion.setRemitente(remitente.get());
        invitacion.setUtilizada(false);
        invitacionRepository.save(invitacion);

        String link = "http://localhost:8080/register?invitacion=" + token;

        emailService.send(emailInvitado, "Te invitaron a un partido",
                "Hola! Te invitaron a unirte a Golazo y participar de un partido. Registrate aquí: " + link);

        return ResponseEntity.ok("Invitación enviada");
    }
}

