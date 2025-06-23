package ar.uba.fi.ingsoft1.todo_template.Repository;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    boolean existsByNombre(String nombre);
    @Query("SELECT e FROM Equipo e JOIN e.miembros m WHERE m = :usuario")
    List<Equipo> findByMiembro(@Param("usuario") User usuario);
    @Query("SELECT e FROM Equipo e LEFT JOIN FETCH e.miembros WHERE e.id = :id")
    Optional<Equipo> findByIdWithMiembros(@Param("id") Long id);
    Optional<Equipo> findByNombre(String nombre);
    List<Equipo> findByCreador(User creador);
    @Query("SELECT e FROM Equipo e LEFT JOIN e.miembros m WHERE m = :user OR e.creador = :user")
    List<Equipo> findByMiembroOrCreador(@Param("user") User user);
}
