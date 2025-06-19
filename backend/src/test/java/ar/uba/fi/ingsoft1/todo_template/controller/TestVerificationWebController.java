package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Model.VerificationToken;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.VerificationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestVerificationWebController {

    @Mock
    private VerificationTokenRepository verificationTokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Model model;

    private VerificationWebController verificationWebController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        verificationWebController = new VerificationWebController(verificationTokenRepository, userRepository);
    }

    @Test
    void testVerifyUserWithInvalidToken() {
        String token = "invalidToken";
        when(verificationTokenRepository.findByToken(token)).thenReturn(Optional.empty());

        String viewName = verificationWebController.verifyUser(token, model);

        verify(model).addAttribute("success", false);
        verify(model).addAttribute("message", "Token inválido.");
        assertEquals("verified", viewName);
    }

    @Test
    void testVerifyUserWithExpiredToken() {
        String token = "expiredToken";
        User user = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        VerificationToken verificationToken = new VerificationToken(token, user, LocalDateTime.now().minusDays(1));

        when(verificationTokenRepository.findByToken(token)).thenReturn(Optional.of(verificationToken));

        String viewName = verificationWebController.verifyUser(token, model);

        verify(model).addAttribute("success", false);
        verify(model).addAttribute("message", "Token expirado.");
        assertEquals("verified", viewName);
    }

    @Test
    void testVerifyUserWithValidToken() {
        String token = "validToken";
        User user = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        VerificationToken verificationToken = new VerificationToken(token, user, LocalDateTime.now().plusDays(1));

        when(verificationTokenRepository.findByToken(token)).thenReturn(Optional.of(verificationToken));

        String viewName = verificationWebController.verifyUser(token, model);

        verify(userRepository).save(user);
        verify(verificationTokenRepository).delete(verificationToken);
        verify(model).addAttribute("success", true);
        verify(model).addAttribute("message", "¡Cuenta verificada exitosamente!");
        assertEquals("verified", viewName);
    }
}