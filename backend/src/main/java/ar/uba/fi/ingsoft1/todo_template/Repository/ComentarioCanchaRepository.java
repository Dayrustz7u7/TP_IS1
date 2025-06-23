package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioCancha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ComentarioCanchaRepository extends JpaRepository<ComentarioCancha, Long> {
    List<ComentarioCancha> findByCanchaIdOrderByFechaDesc(Long canchaId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ComentarioCancha c WHERE c.cancha.id = :canchaId")
    void deleteByCanchaId(@Param("canchaId") Long canchaId);
}