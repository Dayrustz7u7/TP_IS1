package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.RefreshToken;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestRefreshTokenService {

    private RefreshTokenRepository refreshTokenRepository;
    private RefreshTokenService refreshTokenService;
    private final long expirationMillis = 3600000L; // 1 hour
    private final int byteSize = 32;

    @BeforeEach
    void setup() {
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        refreshTokenService = new RefreshTokenService(expirationMillis, byteSize, refreshTokenRepository);
    }

    @Test
    void testCreateFor_ShouldSaveAndReturnRefreshToken() {
        User user = new User(); // You can mock this if needed
        RefreshToken token = refreshTokenService.createFor(user);

        assertNotNull(token.value());
        assertTrue(token.isValid());
        assertEquals(user, token.user());

        verify(refreshTokenRepository).save(token);
    }

    @Test
    void testFindByValue_ShouldReturnTokenIfValidAndDeleteIt() {
        RefreshToken mockToken = mock(RefreshToken.class);
        when(mockToken.isValid()).thenReturn(true);
        when(refreshTokenRepository.findById("valid-token")).thenReturn(Optional.of(mockToken));

        Optional<RefreshToken> result = refreshTokenService.findByValue("valid-token");

        assertTrue(result.isPresent());
        verify(refreshTokenRepository).delete(mockToken);
    }

    @Test
    void testFindByValue_ShouldReturnEmptyIfTokenIsInvalid() {
        RefreshToken mockToken = mock(RefreshToken.class);
        when(mockToken.isValid()).thenReturn(false);
        when(refreshTokenRepository.findById("invalid-token")).thenReturn(Optional.of(mockToken));

        Optional<RefreshToken> result = refreshTokenService.findByValue("invalid-token");

        assertTrue(result.isEmpty());
        verify(refreshTokenRepository).delete(mockToken);
    }

    @Test
    void testFindByValue_ShouldReturnEmptyIfTokenNotFound() {
        when(refreshTokenRepository.findById("missing-token")).thenReturn(Optional.empty());

        Optional<RefreshToken> result = refreshTokenService.findByValue("missing-token");

        assertTrue(result.isEmpty());
        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    void testGetExpirationFor_ShouldReturnFutureTime() {
        Instant now = Instant.now();
        Instant expiration = refreshTokenService.getExpirationFor(now);
        assertTrue(expiration.isAfter(now));
        assertEquals(expiration, now.plusMillis(expirationMillis));
    }

    @Test
    void testGetRandomString_ShouldReturnNonNullUniqueValues() {
        String str1 = refreshTokenService.getRandomString();
        String str2 = refreshTokenService.getRandomString();

        assertNotNull(str1);
        assertNotNull(str2);
        assertNotEquals(str1, str2);
    }
}
