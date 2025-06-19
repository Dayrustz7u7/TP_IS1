package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Model.VerificationToken;
import ar.uba.fi.ingsoft1.todo_template.Repository.VerificationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestVerificationTokenService {

    private VerificationTokenRepository verificationTokenRepository;
    private VerificationTokenService verificationTokenService;

    @BeforeEach
    void setUp() {
        verificationTokenRepository = mock(VerificationTokenRepository.class);
        verificationTokenService = new VerificationTokenService(verificationTokenRepository);
    }

    @Test
    void testCreateVerificationToken() {
        // Arrange
        User user = new User();
        String token = "testToken";
        LocalDateTime expiryDate = LocalDateTime.now().plusDays(1);

        // Act
        verificationTokenService.createVerificationToken(user, token, expiryDate);

        // Assert
        ArgumentCaptor<VerificationToken> captor = ArgumentCaptor.forClass(VerificationToken.class);
        verify(verificationTokenRepository, times(1)).save(captor.capture());
        VerificationToken capturedToken = captor.getValue();

        assertEquals(token, capturedToken.getToken());
        assertEquals(user, capturedToken.getUser());
        assertEquals(expiryDate, capturedToken.getExpiry());
    }
}