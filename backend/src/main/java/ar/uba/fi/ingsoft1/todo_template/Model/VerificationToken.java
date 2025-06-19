package ar.uba.fi.ingsoft1.todo_template.Model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    @OneToOne
    @JoinColumn(nullable = false, name = "user_id")
    private User user;

    private LocalDateTime expiryDate;

    public VerificationToken() {}

    public VerificationToken(String token, User user, LocalDateTime expiryDate) {
        this.token = token;
        this.user = user;
        this.expiryDate = expiryDate;
    }

    public LocalDateTime getExpiry() {
        return expiryDate;
    }

    public User getUser() {
        return this.user;
    }

    public String getToken() {
        return this.token;
    }

    // Getters y setters
}
