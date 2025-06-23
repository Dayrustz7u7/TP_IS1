package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.PasswordResetToken;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.PasswordResetTokenRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestPasswordResetService {

    @Mock private PasswordResetTokenRepository tokenRepo;
    @Mock private UserRepository userRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmailService emailService;

    @InjectMocks private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateResetToken_UserExists_ReturnsTokenAndSendsEmail() {
        // Arrange
        String email = "test@example.com";
        User user = new User(
                "admin",
                "password",
                "Administrador",
                email,
                "30",
                "Masculino",
                "Palermo",
                "https://via.placeholder.com/150x150/007bff/ffffff?text=Admin"
        );

        List<User> users = List.of(user);
        when(userRepo.findAll()).thenReturn(users);

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);

        // Act
        Optional<String> result = passwordResetService.createResetToken(email);

        // Assert
        assertTrue(result.isPresent());
        verify(tokenRepo).save(tokenCaptor.capture());
        verify(emailService).send(eq(email), anyString(), contains(result.get()));

        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertEquals(user, savedToken.getUser());
        assertEquals(result.get(), savedToken.getToken());
    }

    @Test
    void testResetPasswordSuccess() {
        String token = "valid-token";
        String newPassword = "newPassword123";
        User user = new User();
        PasswordResetToken resetToken = new PasswordResetToken(token, user, LocalDateTime.now().plusHours(1));

        when(tokenRepo.findByToken(token)).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedPassword");

        boolean result = passwordResetService.resetPassword(token, newPassword);

        assertTrue(result);
        verify(userRepo).save(user);
        verify(tokenRepo).delete(resetToken);
    }

    @Test
    void testResetPasswordExpiredToken() {
        String token = "expired-token";
        PasswordResetToken resetToken = new PasswordResetToken(token, new User(), LocalDateTime.now().minusHours(1));

        when(tokenRepo.findByToken(token)).thenReturn(Optional.of(resetToken));

        boolean result = passwordResetService.resetPassword(token, "newPassword123");

        assertFalse(result);
        verify(userRepo, never()).save(any(User.class));
        verify(tokenRepo, never()).delete(resetToken);
    }

    @Test
    void testResetPasswordInvalidToken() {
        String token = "invalid-token";

        when(tokenRepo.findByToken(token)).thenReturn(Optional.empty());

        boolean result = passwordResetService.resetPassword(token, "newPassword123");

        assertFalse(result);
        verify(userRepo, never()).save(any(User.class));
        verify(tokenRepo, never()).delete(any(PasswordResetToken.class));
    }
}