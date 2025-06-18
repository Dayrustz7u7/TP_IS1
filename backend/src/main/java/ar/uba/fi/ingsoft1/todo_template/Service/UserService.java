package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.*;
import ar.uba.fi.ingsoft1.todo_template.Repository.InvitacionRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.VerificationTokenRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.VerificationTokenService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.token.TokenService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService implements UserDetailsService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final VerificationTokenRepository verificationTokenRepository;
    private final EmailService emailService;
    private final InvitacionRepository invitacionRepository;
    private final PartidoRepository partidoRepository;



    @Autowired
    UserService(
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            RefreshTokenService refreshTokenService,
            VerificationTokenRepository verificationTokenRepository,
            EmailService emailService, VerificationTokenRepository verificationTokenRepository1, EmailService emailService1, InvitacionRepository invitacionRepository, PartidoRepository partidoRepository) {
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.refreshTokenService = refreshTokenService;
        this.verificationTokenRepository = verificationTokenRepository1;
        this.emailService = emailService1;
        this.invitacionRepository = invitacionRepository;
        this.partidoRepository = partidoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> {
                    var msg = String.format("Username '%s' not found", username);
                    return new UsernameNotFoundException(msg);
                });
    }

    public Optional<TokenDTO> createUser(UserCreateDTO data) {
        if (userRepository.findByEmail(data.email()).isPresent()) {
            throw new IllegalArgumentException("Email ya registrado");
        } else {
            var user = data.asUser(passwordEncoder::encode);
            userRepository.save(user);
            sendVerificationEmail(user);
            return Optional.of(generateTokens(user));
        }
    }

    public Optional<TokenDTO> registrarInvitado(UsuarioInvitadoDTO dto) {
        Optional<Invitacion> optionalInvitacion = invitacionRepository.findByToken(dto.invitacionToken());

        if (optionalInvitacion.isEmpty()) {
            throw new IllegalArgumentException("Invitación no válida");
        }

        Invitacion invitacion = optionalInvitacion.get();

        if (invitacion.isUtilizada()) {
            throw new IllegalArgumentException("Invitación ya utilizada");
        }

        if (invitacion.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invitación expirada");
        }

        // Crear el usuario
        User nuevoUsuario = dto.toUserCreateDTO().asUser(passwordEncoder::encode);
        userRepository.save(nuevoUsuario);

        // Marcar invitación como utilizada
        invitacion.setUtilizada(true);
        invitacionRepository.save(invitacion);

        // Vincular al partido
        Partido partido = invitacion.getPartido();
        partido.getJugadoresInscriptos().add(nuevoUsuario);
        partidoRepository.save(partido);


        sendVerificationEmail(nuevoUsuario);

        return Optional.of(generateTokens(nuevoUsuario));
    }



    public void sendVerificationEmail(User user) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiry = LocalDateTime.now().plusHours(24);

        VerificationToken verificationToken = new VerificationToken(token, user, expiry);
        verificationTokenRepository.save(verificationToken);

        String confirmationLink = "http://localhost:8080/users/verify?token=" + token;
        System.out.println(confirmationLink);

        // Enviar correo (puedes usar JavaMailSender)
        emailService.send(user.getEmail(), "Confirma tu cuenta",
                "Haz clic en este enlace para activar tu cuenta: " + confirmationLink);
    }


    public Optional<TokenDTO> loginUser(UserCredentials data) {
        Optional<User> maybeUser = userRepository.findByEmail(data.email());
        return maybeUser
                .filter(user -> user.isVerified())
                .filter(user -> passwordEncoder.matches(data.password(), user.getPassword()))
                .map(this::generateTokens);
    }


    public Optional<TokenDTO> refresh(RefreshDTO data) {
        return refreshTokenService.findByValue(data.refreshToken())
                .map(RefreshToken::user)
                .map(this::generateTokens);
    }

    private TokenDTO generateTokens(User user) {
        String accessToken = jwtService.createToken(new JwtUserDetails(
                user.getEmail(),
                user.getRole()
        ));
        RefreshToken refreshToken = refreshTokenService.createFor(user);
        return new TokenDTO(accessToken, refreshToken.value());
    }

    public List<EquipoDTO> obtenerEquiposDelUsuario(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<Equipo> equipos = user.getEquipos();  // Esto accede a la lista ManyToMany
        return equipos.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private EquipoDTO mapToDto(Equipo equipo) {
        return new EquipoDTO(equipo);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {return userRepository.findByEmail(email);}
}
