package ar.uba.fi.ingsoft1.todo_template.config.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TestSecurityConfig {

    @Mock
    private JwtAuthFilter authFilter;

    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        securityConfig = new SecurityConfig(authFilter);
    }

    @Test
    void testAuthenticationManager() throws Exception {
        AuthenticationConfiguration config = mock(AuthenticationConfiguration.class);
        AuthenticationManager mockAuthenticationManager = mock(AuthenticationManager.class);

        // Configura el mock para devolver un AuthenticationManager válido
        when(config.getAuthenticationManager()).thenReturn(mockAuthenticationManager);

        AuthenticationManager authenticationManager = securityConfig.authenticationManager(config);
        assertNotNull(authenticationManager);
    }

    @Test
    void testSecurityFilterChain() throws Exception {
        // Crear un mock de HttpSecurity
        org.springframework.security.config.annotation.web.builders.HttpSecurity httpSecurity = mock(org.springframework.security.config.annotation.web.builders.HttpSecurity.class);

        // Configurar los métodos encadenados para que no devuelvan null
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.headers(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(mock(org.springframework.security.web.DefaultSecurityFilterChain.class));


        SecurityFilterChain filterChain = securityConfig.securityFilterChain(httpSecurity);
        assertNotNull(filterChain);
    }

    @Test
    void testCorsConfigurationSource() {
        UrlBasedCorsConfigurationSource corsSource = securityConfig.corsConfigurationSource();
        assertNotNull(corsSource);
    }

    @Test
    void testPasswordEncoder() {
        PasswordEncoder passwordEncoder = securityConfig.passwordEncoder();
        assertNotNull(passwordEncoder);
    }
}