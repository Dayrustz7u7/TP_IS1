package ar.uba.fi.ingsoft1.todo_template.Repository;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CanchaRepository extends JpaRepository<Cancha, Long> {
    List<Cancha> findByZona(String zona);

}
