package ar.uba.fi.ingsoft1.todo_template.Repository;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    boolean existsByNombre(String nombre);
    @Query("SELECT e FROM Equipo e JOIN e.miembros m WHERE m = :usuario")
    List<Equipo> findByMiembro(@Param("usuario") User usuario);
}

