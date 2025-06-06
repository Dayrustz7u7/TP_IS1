package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
}
