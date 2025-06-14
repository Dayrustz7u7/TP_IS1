package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Comentario;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.ComentarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComentarioService {

    @Autowired
    private ComentarioRepository comentarioRepo;

    @Autowired
    private CanchaRepository canchaRepo;

    public List<ComentarioDTO> obtenerComentariosDeCancha(Long canchaId) {
        return comentarioRepo.findByCanchaIdOrderByFechaDesc(canchaId)
                .stream().map(ComentarioDTO::new).toList();
    }

    public void agregarComentario(Long canchaId, String comentario, int puntaje, User user) {
        Cancha cancha = canchaRepo.findById(canchaId)
                .orElseThrow(() -> new RuntimeException("Cancha no encontrada"));

        Comentario c = new Comentario();
        c.setComentario(comentario);
        c.setPuntaje(puntaje);
        c.setAutor(user.getUsername());
        c.setCancha(cancha);

        comentarioRepo.save(c);
    }
}
