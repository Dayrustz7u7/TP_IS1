package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoMapper;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.EquipoService;
import ar.uba.fi.ingsoft1.todo_template.Service.PartidoService;
import ar.uba.fi.ingsoft1.todo_template.Service.UserService;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestEquipoRestController {

    @Mock
    private EquipoService equipoService;

    @Mock
    private UserService userService;

    @Mock
    private EquipoRepository equipoRepository;

    @Mock
    private PartidoService partidoService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private EquipoRestController equipoRestController;

    @Mock
    private PartidoRepository partidoRepository;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrearEquipo_UsuarioAutenticado() {
        JwtUserDetails userDetails = mock(JwtUserDetails.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.username()).thenReturn("test@example.com");

        User dummyUser = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(dummyUser));

        EquipoDTO request = new EquipoDTO();
        Equipo equipo = new Equipo();
        equipo.setMiembros(new ArrayList<>());
        EquipoDTOResponse response = new EquipoDTOResponse(equipo);
        when(equipoService.crearEquipo(request, dummyUser)).thenReturn(response);

        ResponseEntity<?> result = equipoRestController.crearEquipo(request, authentication);

        assertEquals(ResponseEntity.ok(response), result);
        verify(equipoService).crearEquipo(request, dummyUser);
    }

    @Test
    void testCrearEquipo_UsuarioNoAutenticado() {
        when(authentication.getPrincipal()).thenReturn(null);

        EquipoDTO request = new EquipoDTO();
        ResponseEntity<?> result = equipoRestController.crearEquipo(request, authentication);

        assertEquals(ResponseEntity.status(401).build(), result);
    }

    @Test
    void testDeleteEquipo_EquipoExistente() {
        Equipo equipo = new Equipo("Equipo Test");
        equipo.setId(1L);
        when(equipoRepository.findById(1L)).thenReturn(Optional.of(equipo));
        when(equipoService.deleteById(1L)).thenReturn(true);

        ResponseEntity<Void> result = equipoRestController.deleteEquipo(1L);

        assertEquals(ResponseEntity.noContent().build(), result);
        verify(equipoRepository).findById(1L);
        verify(equipoService).deleteById(1L);
    }

    @Test
    void testDeleteEquipo_EquipoNoExistente() {
        when(equipoService.deleteById(1L)).thenReturn(false);

        ResponseEntity<Void> result = equipoRestController.deleteEquipo(1L);

        assertEquals(ResponseEntity.notFound().build(), result);
    }

    @Test
    void testObtenerEquipo_EquipoExistente() {
        Equipo equipo = new Equipo();
        equipo.setId(1L);
        equipo.setMiembros(new ArrayList<>());
        when(equipoService.findByIdWithMiembros(1L)).thenReturn(Optional.of(equipo));

        EquipoDTO dto = new EquipoDTO();
        try (var mockedStatic = mockStatic(EquipoMapper.class)) {
            mockedStatic.when(() -> EquipoMapper.toDTO(equipo)).thenReturn(dto);

            ResponseEntity<EquipoDTO> result = equipoRestController.obtenerEquipo(1L);

            assertEquals(ResponseEntity.ok(dto), result);
        }
    }

    @Test
    void testObtenerEquipo_EquipoNoExistente() {
        when(equipoService.findByIdWithMiembros(1L)).thenReturn(Optional.empty());

        ResponseEntity<EquipoDTO> result = equipoRestController.obtenerEquipo(1L);

        assertEquals(ResponseEntity.notFound().build(), result);
    }
}