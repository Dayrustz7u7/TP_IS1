package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestCanchaService {

    @Mock
    private CanchaRepository canchaRepository;

    @Mock
    private PartidoRepository partidoRepository;

    @Mock
    private CanchaValidationService validationService;

    @InjectMocks
    private CanchaService canchaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testObtenerTodasLasCanchas() {
        when(canchaRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(canchaService.obtenerTodasLasCanchas().isEmpty());
        verify(canchaRepository, times(1)).findAll();
    }

    @Test
    void testObtenerCanchaPorId() {
        try {
            Cancha cancha = new Cancha(
                    "Cancha Dummy",
                    "Zona Norte",
                    "Césped Natural",
                    true,
                    "Av. Siempre Viva 123",
                    "Cancha ideal para partidos amistosos",
                    "http://example.com/foto.jpg",
                    true);

            Field idField = Cancha.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(cancha, 1L);

            when(canchaRepository.findById(1L)).thenReturn(Optional.of(cancha));

            Optional<Cancha> result = canchaService.obtenerCanchaPorId(1L);
            assertTrue(result.isPresent());
            assertEquals(1L, result.get().getId());
            verify(canchaRepository, times(1)).findById(1L);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Error al establecer el campo id: " + e.getMessage());
        }
    }

    @Test
    void testEditarCancha() throws ItemNotFoundException, CanchaEditException {
        Cancha cancha = new Cancha(
                "Cancha Dummy",
                "Zona Norte",
                "Césped Natural",
                true,
                "Av. Siempre Viva 123",
                "Cancha ideal para partidos amistosos",
                "http://example.com/foto.jpg",
                true);
        CanchaDTO canchaDTO = new CanchaDTO(cancha);
        canchaDTO.setNombre("Nueva Cancha");

        when(canchaRepository.findById(1L)).thenReturn(Optional.of(cancha));
        when(canchaRepository.save(any(Cancha.class))).thenReturn(cancha);

        Cancha result = canchaService.editarCancha(1L, canchaDTO);
        assertNotNull(result);
        assertEquals("Nueva Cancha", result.getNombre());
        verify(canchaRepository, times(1)).findById(1L);
        verify(canchaRepository, times(1)).save(any(Cancha.class));
    }

    @Test
    void testEliminarCancha() throws ItemNotFoundException, CanchaEditException {
        Cancha cancha = new Cancha();

        when(canchaRepository.findById(1L)).thenReturn(Optional.of(cancha));
        doNothing().when(canchaRepository).delete(cancha);

        canchaService.eliminarCancha(1L);
        verify(canchaRepository, times(1)).findById(1L);
        verify(canchaRepository, times(1)).delete(cancha);
    }
}