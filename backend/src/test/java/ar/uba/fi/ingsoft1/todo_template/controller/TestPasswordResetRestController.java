package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.PasswordResetDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.PasswordResetRequestDTO;
import ar.uba.fi.ingsoft1.todo_template.Service.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestPasswordResetRestController {

    @Mock
    private PasswordResetService passwordResetService;

    @InjectMocks
    private PasswordResetRestController passwordResetRestController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRequestReset_Success() {
        String email = "test@example.com";
        String token = "mockToken";
        PasswordResetRequestDTO requestDTO = new PasswordResetRequestDTO(email);


        when(passwordResetService.createResetToken(email)).thenReturn(Optional.of(token));

        ResponseEntity<String> response = passwordResetRestController.requestReset(requestDTO);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Recover link: http://localhost:8080/password/reset?token=" + token, response.getBody());
        verify(passwordResetService, times(1)).createResetToken(email);
    }

    @Test
    void testRequestReset_Failure() {
        String email = "test@example.com";
        PasswordResetRequestDTO requestDTO = new PasswordResetRequestDTO(email);


        when(passwordResetService.createResetToken(email)).thenReturn(Optional.empty());

        ResponseEntity<String> response = passwordResetRestController.requestReset(requestDTO);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("No se encontro un usuario con ese mail", response.getBody());
        verify(passwordResetService, times(1)).createResetToken(email);
    }

    @Test
    void testResetPassword_Success() {
        String token = "mockToken";
        String newPassword = "newPassword123";
        PasswordResetDTO resetDTO = new PasswordResetDTO(token, newPassword);

        when(passwordResetService.resetPassword(token, newPassword)).thenReturn(true);

        ResponseEntity<String> response = passwordResetRestController.resetPassword(resetDTO);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Contraseña actualizada correctamente.", response.getBody());
        verify(passwordResetService, times(1)).resetPassword(token, newPassword);
    }

    @Test
    void testResetPassword_Failure() {
        String token = "mockToken";
        String newPassword = "newPassword123";
        PasswordResetDTO resetDTO = new PasswordResetDTO(token, newPassword);


        when(passwordResetService.resetPassword(token, newPassword)).thenReturn(false);

        ResponseEntity<String> response = passwordResetRestController.resetPassword(resetDTO);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Token invalido o expirado.", response.getBody());
        verify(passwordResetService, times(1)).resetPassword(token, newPassword);
    }
}