package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.PasswordResetToken;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Model.VerificationToken;
import ar.uba.fi.ingsoft1.todo_template.Repository.PasswordResetTokenRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private PasswordResetTokenRepository tokenRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final EmailService emailService;

    PasswordResetService(EmailService emailService) {
        this.emailService = emailService;
    }

    PasswordResetService(
            PasswordResetTokenRepository tokenRepo,
            UserRepository userRepo,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.tokenRepo = tokenRepo;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }
    public Optional<String> createResetToken(String email) {
        return userRepo.findAll().stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .map(user -> {
                    String token = UUID.randomUUID().toString();
                    PasswordResetToken resetToken = new PasswordResetToken(token, user, LocalDateTime.now().plusHours(1));
                    tokenRepo.save(resetToken);
                    emailService.send(email, "Password reset token generated", "Utilice este código para restablecer su contraseña: " + token);
                    return resetToken.getToken();
                });
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> optionalToken = tokenRepo.findByToken(token);
        if (optionalToken.isEmpty()) return false;

        PasswordResetToken resetToken = optionalToken.get();
        if (resetToken.getExpirationDate().isBefore(LocalDateTime.now())) return false;

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);
        tokenRepo.delete(resetToken);

        return true;
    }
}