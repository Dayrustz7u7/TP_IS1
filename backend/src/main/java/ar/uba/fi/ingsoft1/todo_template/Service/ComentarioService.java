package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioCanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.ComentarioUsuarioDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioCancha;
import ar.uba.fi.ingsoft1.todo_template.Model.ComentarioUsuario;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.ComentarioCanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.ComentarioUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComentarioService {

    @Autowired
    private ComentarioCanchaRepository comentarioCanchaRepo;
    private ComentarioUsuarioRepository comentarioUsuarioRepo;
    @Autowired
    private CanchaRepository canchaRepo;


    public List<ComentarioCanchaDTO> obtenerComentariosDeCancha(Long canchaId) {
        return comentarioCanchaRepo.findByCanchaIdOrderByFechaDesc(canchaId)
                .stream().map(ComentarioCanchaDTO::new).toList();
    }

    public void agregarComentarioCanchas(Long canchaId, String comentario, int puntaje, User user) {
        Cancha cancha = canchaRepo.findById(canchaId)
                .orElseThrow(() -> new RuntimeException("Cancha no encontrada"));

        ComentarioCancha c = new ComentarioCancha();
        c.setTexto(comentario);
        c.setPuntaje(puntaje);
        c.setAutor(user.getUsername());
        c.setCancha(cancha);

        comentarioCanchaRepo.save(c);
    }

    public List<ComentarioUsuarioDTO> obtenerComentariosDelUsuario(Long userId) {
        return comentarioUsuarioRepo.findByUsuario_IdOrderByFechaDesc(userId)
                .stream().map(ComentarioUsuarioDTO::new).toList();
    }

    public void agregarComentarioUsuario(User usuario, User autor, String texto, int puntaje) {
        ComentarioUsuario comentario = new ComentarioUsuario();
        comentario.setTexto(texto);
        comentario.setPuntaje(puntaje);
        comentario.setUser(usuario);
        comentario.setAutor(autor.getUsername());

        comentarioUsuarioRepo.save(comentario);
    }

}
