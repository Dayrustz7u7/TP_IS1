package ar.uba.fi.ingsoft1.todo_template.controller;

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
    @Operation(summary = "Request a token to reset given user's email")
    public ResponseEntity<String> requestReset(@RequestParam String email) {
        return passwordResetService.createResetToken(email)
                .map(token -> {
                    String url = "http://localhost:8080/password/reset?token=" + token;
                    return ResponseEntity.ok("Recover link: " + url);
                })
                .orElse(ResponseEntity.badRequest().body("User with that mail not found."));
    }

    @PostMapping("/reset")
    @Operation(summary = "Reset password of user with given token")
    public ResponseEntity<String> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword
    ) {
        boolean result = passwordResetService.resetPassword(token, newPassword);
        return result ?
                ResponseEntity.ok("Password updated successfully.") :
                ResponseEntity.badRequest().body("Invalid or expired token.");
    }
}
