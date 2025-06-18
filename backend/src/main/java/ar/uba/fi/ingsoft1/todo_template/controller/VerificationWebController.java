package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Model.VerificationToken;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Optional;

@Controller
public class VerificationWebController {

    private final VerificationTokenRepository verificationTokenRepository;
    private final UserRepository userRepository;

    @Autowired
    public VerificationWebController(VerificationTokenRepository verificationTokenRepository, UserRepository userRepository) {
        this.verificationTokenRepository = verificationTokenRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/verify-token")
    public String verifyUser(@RequestParam("token") String token, Model model) {
        Optional<VerificationToken> optionalToken = verificationTokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            model.addAttribute("success", false);
            model.addAttribute("message", "Token inválido.");
            return "verified";
        }

        VerificationToken verificationToken = optionalToken.get();

        if (verificationToken.getExpiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("success", false);
            model.addAttribute("message", "Token expirado.");
            return "verified";
        }

        User user = verificationToken.getUser();
        user.setVerified(true);
        userRepository.save(user);

        verificationTokenRepository.delete(verificationToken);

        model.addAttribute("success", true);
        model.addAttribute("message", "¡Cuenta verificada exitosamente!");
        return "verified";
    }
} 