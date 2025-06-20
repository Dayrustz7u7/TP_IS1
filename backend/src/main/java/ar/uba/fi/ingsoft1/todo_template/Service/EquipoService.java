package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.EquipoDTOResponse;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EquipoService {


    public EquipoService(EquipoRepository equipoRepository, UserRepository userRepository) {
        this.equipoRepository = equipoRepository;
        this.userRepository = userRepository;
    }

    @Autowired
    private EquipoRepository equipoRepository;

    @Autowired
    private UserRepository userRepository;

    public EquipoDTOResponse crearEquipo(EquipoDTO request, User creador) {
        if (request.getMiembrosEmails() == null || request.getMiembrosEmails().isEmpty()) {
            throw new IllegalArgumentException("El equipo debe tener al menos un miembro.");
        }

        if (equipoRepository.existsByNombre(request.getNombre())) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre.");
        }

        List<User> miembros = userRepository.findAllByEmailIn(request.getMiembrosEmails());

        if (miembros.size() != request.getMiembrosEmails().size()) {
            throw new IllegalArgumentException("Uno o más emails no corresponden a usuarios existentes.");
        }

        Equipo equipo = new Equipo();
        equipo.setNombre(request.getNombre());
        equipo.setMiembros(miembros);
        equipo.setLogo(request.getLogo());
        equipo.setColorPrincipal(request.getColorPrincipal());
        equipo.setColorSecundario(request.getColorSecundario());
        equipo.setNivel(request.getNivel());
        equipo.setCreador(creador);

        return new EquipoDTOResponse(equipoRepository.save(equipo));
    }


    public boolean deleteById(Long id) {
        if (equipoRepository.existsById(id)) {
            equipoRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    @Transactional()
    public Optional<Equipo> findByIdWithMiembros(Long id) {
        return equipoRepository.findByIdWithMiembros(id);
    }

    @Transactional()
    public Equipo save(Equipo equipo) {
        return equipoRepository.save(equipo);
    }
}
