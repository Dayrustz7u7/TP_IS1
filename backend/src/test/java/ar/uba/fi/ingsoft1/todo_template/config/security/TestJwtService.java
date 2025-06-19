package ar.uba.fi.ingsoft1.todo_template.config.security;

import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TestJwtService {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // Genera una clave segura de al menos 256 bits y la convierte a Base64
        String secret = Base64.getEncoder().encodeToString(
                io.jsonwebtoken.security.Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256).getEncoded()
        );
        Long expiration = 3600000L; // 1 hora en milisegundos
        jwtService = new JwtService(secret, expiration);
    }

    @Test
    void testCreateToken() {
        JwtUserDetails userDetails = new JwtUserDetails("testUser", "ROLE_USER");
        String token = jwtService.createToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractVerifiedUserDetailsValidToken() {
        JwtUserDetails userDetails = new JwtUserDetails("testUser", "ROLE_USER");
        String token = jwtService.createToken(userDetails);

        Optional<JwtUserDetails> extractedDetails = jwtService.extractVerifiedUserDetails(token);

        assertTrue(extractedDetails.isPresent());
        assertEquals("testUser", extractedDetails.get().username());
        assertEquals("ROLE_USER", extractedDetails.get().role());
    }

    @Test
    void testExtractVerifiedUserDetailsInvalidToken() {
        String invalidToken = "invalid.token";

        Optional<JwtUserDetails> extractedDetails = jwtService.extractVerifiedUserDetails(invalidToken);

        assertFalse(extractedDetails.isPresent());
    }

    @Test
    void testExtractVerifiedUserDetailsTamperedToken() {
        JwtUserDetails userDetails = new JwtUserDetails("testUser", "ROLE_USER");
        String token = jwtService.createToken(userDetails);

        String tamperedToken = token + "tampered";

        Optional<JwtUserDetails> extractedDetails = jwtService.extractVerifiedUserDetails(tamperedToken);

        assertFalse(extractedDetails.isPresent());
    }
}