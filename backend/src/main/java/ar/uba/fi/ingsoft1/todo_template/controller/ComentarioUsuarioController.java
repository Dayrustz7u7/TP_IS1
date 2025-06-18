package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioUsuarioDTO;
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
@RequestMapping("/users/{userId}/comentarios")
public class ComentarioUsuarioController {
    private final UserRepository userRepository;
    private ComentarioService comentarioService;


    @Autowired
    public ComentarioUsuarioController(ComentarioService comentarioService, UserRepository userRepository) {
        this.comentarioService = comentarioService;
        this.userRepository = userRepository;
    }

    @GetMapping

    public List<ComentarioUsuarioDTO> listarComentarios(@PathVariable Long usuarioId) {
        try {
            List<ComentarioUsuarioDTO> comentarios = comentarioService.obtenerComentariosDelUsuario(usuarioId);
            return comentarios;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping
    public ResponseEntity<String> agregarComentarioUsuario(
            @PathVariable Long usuarioAfectadoId,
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

        Optional<User> usuarioAfectadoOpt = userRepository.findById(usuarioAfectadoId);
        if (usuarioAfectadoOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        User usuarioAfectado = usuarioAfectadoOpt.get();
        User autor = userOpt.get();

        try {
            String texto = (String) payload.get("texto");
            String puntajeStr = String.valueOf(payload.get("puntaje"));
            Integer puntaje = Integer.parseInt(puntajeStr);

            if (texto == null || puntaje == null) {
                return ResponseEntity.badRequest().build();
            }

            comentarioService.agregarComentarioUsuario(usuarioAfectado, autor, texto, puntaje);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }

    }
}
