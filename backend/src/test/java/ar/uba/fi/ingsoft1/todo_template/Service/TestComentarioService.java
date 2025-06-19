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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestComentarioService {

    @Mock
    private ComentarioCanchaRepository comentarioCanchaRepo;

    @Mock
    private ComentarioUsuarioRepository comentarioUsuarioRepo;

    @Mock
    private CanchaRepository canchaRepo;

    @InjectMocks
    private ComentarioService comentarioService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testObtenerComentariosDeCancha() {
        Long canchaId = 1L;
        ComentarioCancha comentario = new ComentarioCancha();
        comentario.setTexto("Buen lugar");
        comentario.setPuntaje(5);

        when(comentarioCanchaRepo.findByCanchaIdOrderByFechaDesc(canchaId))
                .thenReturn(List.of(comentario));

        List<ComentarioCanchaDTO> comentarios = comentarioService.obtenerComentariosDeCancha(canchaId);

        assertEquals(1, comentarios.size());
        assertEquals("Buen lugar", comentarios.get(0).getTexto());
    }

    @Test
    void testAgregarComentarioCancha() {
        Long canchaId = 1L;
        String comentarioTexto = "Excelente cancha";
        int puntaje = 4;
        User user = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );

        Cancha cancha = new Cancha();
        when(canchaRepo.findById(canchaId)).thenReturn(Optional.of(cancha));

        comentarioService.agregarComentarioCancha(canchaId, comentarioTexto, puntaje, user);

        verify(comentarioCanchaRepo, times(1)).save(any(ComentarioCancha.class));
    }

    @Test
    void testObtenerComentariosDelUsuario() {
        Long userId = 1L;
        ComentarioUsuario comentario = new ComentarioUsuario();
        comentario.setTexto("Buen servicio");
        comentario.setPuntaje(5);

        when(comentarioUsuarioRepo.findByUsuario_IdOrderByFechaDesc(userId))
                .thenReturn(List.of(comentario));

        List<ComentarioUsuarioDTO> comentarios = comentarioService.obtenerComentariosDelUsuario(userId);

        assertEquals(1, comentarios.size());
        assertEquals("Buen servicio", comentarios.get(0).getTexto());
    }

    @Test
    void testAgregarComentarioUsuario() {
        User usuario = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        User autor = new User(
                "Autor",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        String texto = "Comentario de prueba";
        int puntaje = 3;

        comentarioService.agregarComentarioUsuario(usuario, autor, texto, puntaje);

        verify(comentarioUsuarioRepo, times(1)).save(any(ComentarioUsuario.class));
    }
}