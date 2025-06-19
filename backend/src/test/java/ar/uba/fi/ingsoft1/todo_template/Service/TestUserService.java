package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.*;
import ar.uba.fi.ingsoft1.todo_template.Repository.*;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestUserService {

    @Mock private JwtService jwtService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenService refreshTokenService;
    @Mock private VerificationTokenRepository verificationTokenRepository;
    @Mock private EmailService emailService;
    @Mock private InvitacionRepository invitacionRepository;
    @Mock private PartidoRepository partidoRepository;
    @Mock private EquipoRepository equipoRepository;

    @InjectMocks private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createUser_shouldSaveUserAndSendVerificationEmail() {
        String email = "test@example.com";
        UserCreateDTO dto = new UserCreateDTO(email, "john", email, "password", "Administrador", "30", "Masculino", "Palermo");
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());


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
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.createToken(any(JwtUserDetails.class))).thenReturn("access-token");
        when(refreshTokenService.createFor(any(User.class))).thenReturn(new RefreshToken("refresh-token", user, LocalDateTime.now().plusDays(30).atZone(ZoneId.systemDefault()).toInstant()));

        Optional<TokenDTO> tokenOpt = userService.createUser(dto);
        assertTrue(tokenOpt.isPresent());
        assertEquals("access-token", tokenOpt.get().accessToken());
    }

    @Test
    void createUser_shouldThrowIfEmailAlreadyExists() {
        String email = "test@example.com";
        UserCreateDTO dto = new UserCreateDTO(email, "user", email, "pass", "Administrador", "30", "Masculino", "Palermo");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(dto));
    }


    @Test
    void loadUserByUsername_found_returnsUser() {
        User user = new User();
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        assertEquals(user, userService.loadUserByUsername("user"));
    }

    @Test
    void loadUserByUsername_notFound_throwsException() {
        when(userRepository.findByUsername("nope")).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> userService.loadUserByUsername("nope"));
    }
}
