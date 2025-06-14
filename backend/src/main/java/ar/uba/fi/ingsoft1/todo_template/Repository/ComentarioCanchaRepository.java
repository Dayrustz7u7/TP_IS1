package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioCancha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComentarioCanchaRepository extends JpaRepository<ComentarioCancha, Long> {
    List<ComentarioCancha> findByCanchaIdOrderByFechaDesc(Long canchaId);
}
