package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findAllByUsernameIn(List<String> miembrosUsernames);
    List<User> findAllByEmailIn(List<String> emails);
    boolean existsByEmail(String email);
}
