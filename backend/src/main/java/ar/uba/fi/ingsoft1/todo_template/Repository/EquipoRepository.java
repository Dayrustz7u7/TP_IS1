package ar.uba.fi.ingsoft1.todo_template.Repository;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    boolean existsByNombre(String nombre);
}

