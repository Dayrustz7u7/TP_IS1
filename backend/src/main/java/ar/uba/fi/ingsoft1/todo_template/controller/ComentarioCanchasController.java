package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioCanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.ComentarioService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/canchas/{canchaId}/comentarios")
public class ComentarioCanchasController {
    private final UserRepository userRepository;
    private ComentarioService comentarioService;


    @Autowired
    public ComentarioCanchasController(ComentarioService comentarioService, UserRepository userRepository) {
        this.comentarioService = comentarioService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ComentarioCanchaDTO> listarComentarios(@PathVariable Long canchaId) {
        try {
            List<ComentarioCanchaDTO> comentarios = comentarioService.obtenerComentariosDeCancha(canchaId);
            return comentarios;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping
    public ResponseEntity<String> agregarComentarioCanchas(
            @PathVariable Long canchaId,
            @RequestBody Map<String, Object> payload,
            @AuthenticationPrincipal JwtUserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = userDetails.username();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        User user = userOpt.get();
        try {
            String texto = (String) payload.get("texto");
            String puntajeStr = String.valueOf(payload.get("puntaje"));
            Integer puntaje = Integer.parseInt(puntajeStr);

            if (texto == null || puntaje == null) {
                return ResponseEntity.badRequest().build();
            }

            comentarioService.agregarComentarioCanchas(canchaId, texto, puntaje, user);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace(); // VER ESTO EN CONSOLA
            return ResponseEntity.internalServerError().build();
        }
    }
}
