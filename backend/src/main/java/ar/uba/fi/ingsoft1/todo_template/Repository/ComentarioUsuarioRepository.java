package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComentarioUsuarioRepository extends JpaRepository<ComentarioUsuario, Long> {
    List<ComentarioUsuario> findByUsuario_IdOrderByFechaDesc(Long usuarioId);
}