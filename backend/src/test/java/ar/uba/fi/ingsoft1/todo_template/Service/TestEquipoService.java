package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class TestEquipoService {

    private EquipoService equipoService;

    @Mock
    private EquipoRepository equipoRepository;
    @Mock
    private UserRepository userRepository;
    @BeforeEach
    void setUp() {
        equipoRepository = mock(EquipoRepository.class);
        userRepository = mock(UserRepository.class);
        equipoService = new EquipoService(equipoRepository, userRepository); // Inyectar ambos mocks
    }

    @Test
    void testCrearEquipo() {
        EquipoDTO equipoDTO = new EquipoDTO();
        equipoDTO.setNombre("Equipo1");
        equipoDTO.setMiembrosEmails(List.of("miembro1@example.com"));

        User user = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "miembro1@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        Equipo equipo = new Equipo("Equipo1");
        equipo.setMiembros(List.of(user)); // Inicializar la lista de miembros

        when(userRepository.findAllByEmailIn(List.of("miembro1@example.com"))).thenReturn(List.of(user));
        when(equipoRepository.save(any(Equipo.class))).thenReturn(equipo);

        EquipoDTOResponse resultado = equipoService.crearEquipo(equipoDTO, user);

        assertNotNull(resultado);
        assertEquals("Equipo1", resultado.getNombre());
        verify(equipoRepository, times(1)).save(any(Equipo.class));
        verify(userRepository, times(1)).findAllByEmailIn(List.of("miembro1@example.com"));
    }

    @Test
    void testObtenerEquipoPorId() {
        Equipo equipo = new Equipo("Equipo1");
        when(equipoRepository.findById(1L)).thenReturn(Optional.of(equipo));

        Optional<Equipo> optionalEquipo = equipoRepository.findById(1L);
        Equipo resultado = optionalEquipo.orElseThrow(() -> new RuntimeException("Equipo no encontrado"));

        assertNotNull(resultado);
        assertEquals("Equipo1", resultado.getNombre());
        verify(equipoRepository, times(1)).findById(1L);
    }
}