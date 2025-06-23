package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Service.CanchaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TestCanchaRestController {

    @Mock
    private CanchaService canchaService;

    @InjectMocks
    private CanchaRestController canchaRestController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testListarCanchas() {
        // Arrange
        ar.uba.fi.ingsoft1.todo_template.Model.Cancha canchaModel = new ar.uba.fi.ingsoft1.todo_template.Model.Cancha();
        List<ar.uba.fi.ingsoft1.todo_template.Model.Cancha> canchasMock = Collections.singletonList(canchaModel);
        when(canchaService.obtenerCanchasPorFiltros(null, null, null)).thenReturn(canchasMock);

        // Act
        ResponseEntity<List<CanchaDTO>> response = canchaRestController.listarCanchas(null, null, null);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
        verify(canchaService, times(1)).obtenerCanchasPorFiltros(null, null, null);
    }

    @Test
    void testObtenerCancha() {
        // Arrange
        Long id = 1L;
        ar.uba.fi.ingsoft1.todo_template.Model.Cancha canchaModel = new ar.uba.fi.ingsoft1.todo_template.Model.Cancha();
        when(canchaService.obtenerCanchaPorId(id)).thenReturn(java.util.Optional.of(canchaModel));

        // Act
        ResponseEntity<CanchaDTO> response = canchaRestController.obtenerCancha(id);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(canchaModel.getId(), response.getBody().getId()); // Ajusta según los atributos relevantes
        verify(canchaService, times(1)).obtenerCanchaPorId(id);
    }

    @Test
    void testObtenerCanchaNotFound() {
        // Arrange
        Long id = 1L;
        when(canchaService.obtenerCanchaPorId(id)).thenReturn(java.util.Optional.empty());

        // Act
        ResponseEntity<CanchaDTO> response = canchaRestController.obtenerCancha(id);

        // Assert
        assertEquals(404, response.getStatusCodeValue());
        verify(canchaService, times(1)).obtenerCanchaPorId(id);
    }
}