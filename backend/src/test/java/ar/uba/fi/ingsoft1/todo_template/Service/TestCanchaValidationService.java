package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

class TestCanchaValidationService {

    @Mock
    private CanchaRepository canchaRepository;

    @InjectMocks
    private CanchaValidationService canchaValidationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testValidarDatosBasicos_NombreVacio() {
        CanchaDTO canchaDTO = new CanchaDTO();
        canchaDTO.setNombre("");
        canchaDTO.setUbicacion("Ubicación válida");

        assertThrows(CanchaEditException.class, () -> canchaValidationService.validarEdicionCancha(1L, canchaDTO));
    }

    @Test
    void testValidarNombreUnico_NombreDuplicado() {
        CanchaDTO canchaDTO = new CanchaDTO();
        canchaDTO.setNombre("Cancha A");
        canchaDTO.setUbicacion("Ubicación A");
        try {
            Cancha canchaExistente = new Cancha(
                    "Cancha A",
                    "Zona Norte",
                    "Césped Natural",
                    true,
                    "Ubicación A",
                    "Cancha ideal para partidos amistosos",
                    "http://example.com/foto.jpg",
                    true);

            Field idField = Cancha.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(canchaExistente, 2L);

            when(canchaRepository.findAll()).thenReturn(List.of(canchaExistente));

            assertThrows(CanchaEditException.class, () -> canchaValidationService.validarEdicionCancha(1L, canchaDTO));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Error al establecer el campo id: " + e.getMessage());
        }
    }

    @Test
    void testValidarZonaValida_ZonaInvalida() {
        CanchaDTO canchaDTO = new CanchaDTO();
        canchaDTO.setNombre("Cancha válida");
        canchaDTO.setUbicacion("Ubicación válida");
        canchaDTO.setZona("Zona inválida");

        assertThrows(CanchaEditException.class, () -> canchaValidationService.validarEdicionCancha(1L, canchaDTO));
    }

    @Test
    void testValidarEdicionCancha_ValidacionExitosa() throws CanchaEditException {
        CanchaDTO canchaDTO = new CanchaDTO();
        canchaDTO.setNombre("Cancha válida");
        canchaDTO.setUbicacion("Ubicación válida");
        canchaDTO.setZona("Palermo");

        when(canchaRepository.findAll()).thenReturn(Collections.emptyList());

        canchaValidationService.validarEdicionCancha(1L, canchaDTO);
    }
}