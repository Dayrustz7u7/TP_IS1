package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.Service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/password")
@Tag(name = "3 - Password recover")
public class PasswordResetRestController {

    @Autowired
    private PasswordResetService passwordResetService;

    @PostMapping("/request-reset")
    @Operation(summary = "Solicita un token para el mail dado")
    public ResponseEntity<String> requestReset(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        return passwordResetService.createResetToken(email)
                .map(token -> {
                    String url = "http://localhost:8080/password/reset?token=" + token;
                    return ResponseEntity.ok("Recover link: " + url);
                })
                .orElse(ResponseEntity.badRequest().body("No se encontro un usuario con ese mail"));
    }

    @PostMapping("/reset")
    @Operation(summary = "Restablece la contraseña del usuario con el token dado")
    public ResponseEntity<String> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword
    ) {
        boolean result = passwordResetService.resetPassword(token, newPassword);
        return result ?
                ResponseEntity.ok("Contraseña actualizada correctamente.") :
                ResponseEntity.badRequest().body("Token invalido o expirado.");
    }
}
