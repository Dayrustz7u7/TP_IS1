package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/*
@Service
public class EquipoService {

    private static EquipoRepository equipoRepository = null;
    private final UserRepository userRepository;

    public EquipoService(EquipoRepository equipoRepository, UserRepository userRepository) {
        this.equipoRepository = equipoRepository;
        this.userRepository = userRepository;
    }

    public List<Equipo> obtenerTodosLosEquipos() {
        return equipoRepository.findAll();
    }
    public static Optional<Equipo> obtenerEquipoPorId(Long id) {
        return equipoRepository.findById(id);
    }

    public EquipoDTO crearEquipo(EquipoDTO dto) {
        Equipo equipo = new Equipo();
        equipo.setNombre(dto.getNombre());

        List<User> miembros = userRepository.findAllByUsernameIn(dto.getMiembrosUsernames());
        for (User user : miembros) {
            user.setEquipo(equipo);
        }

        if (equipoRepository.findByNombre(equipo.getNombre()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya existe un equipo con ese nombre.");
        }

        equipo.setMiembros(miembros);
        Equipo guardado = equipoRepository.save(equipo);

        return new EquipoDTO(guardado); // construir DTO dentro del contexto de persistencia
    }

}*/
@Service
public class EquipoService {

    @Autowired
    private EquipoRepository equipoRepository;

    @Autowired
    private UserRepository userRepository;

    public EquipoDTOResponse crearEquipo(EquipoDTO request) {
        if (request.getMiembrosUsernames() == null || request.getMiembrosUsernames().isEmpty()) {
            throw new IllegalArgumentException("El equipo debe tener al menos un miembro.");
        }

        if (equipoRepository.existsByNombre(request.getNombre())) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre.");
        }

        List<User> miembros = userRepository.findAllByUsernameIn(request.getMiembrosUsernames());

        if (miembros.size() != request.getMiembrosUsernames().size()) {
            throw new IllegalArgumentException("Uno o más usuarios no existen.");
        }

        Equipo equipo = new Equipo();
        equipo.setNombre(request.getNombre());
        equipo.setMiembros(new HashSet<>(miembros));

        return new EquipoDTOResponse(equipoRepository.save(equipo));
    }
}

