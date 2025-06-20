package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.PasswordResetDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.PasswordResetRequestDTO;
import ar.uba.fi.ingsoft1.todo_template.Service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/password")
@Tag(name = "3 - Password recover")
public class PasswordResetRestController {

    @Autowired
    private PasswordResetService passwordResetService;

    @PostMapping("/request-reset")
    @Operation(summary = "Solicita un token para el mail dado")
    public ResponseEntity<String> requestReset(@RequestBody PasswordResetRequestDTO body) {
        String email = body.getEmail();
        return passwordResetService.createResetToken(email)
                .map(token -> {
                    String url = "http://localhost:8080/password/reset?token=" + token;
                    return ResponseEntity.ok("Recover link: " + url);
                })
                .orElse(ResponseEntity.badRequest().body("No se encontro un usuario con ese mail"));
    }

    @PostMapping("/reset")
    @Operation(summary = "Restablece la contraseña del usuario con el token dado")
    public ResponseEntity<String> resetPassword(@RequestBody PasswordResetDTO body ) {
        boolean result = passwordResetService.resetPassword(body.getToken(), body.getNewPassword());
        return result ?
                ResponseEntity.ok("Contraseña actualizada correctamente.") :
                ResponseEntity.badRequest().body("Token invalido o expirado.");
    }
}
