package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.*;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalTime;
import java.time.LocalDate;

@Service
public class PartidoService {
    private PartidoRepository partidoRepository;
    private CanchaRepository canchaRepository;
    private UserRepository userRepository;
    private EquipoRepository equipoRepository;

    public PartidoService(PartidoRepository partidoRepository, CanchaRepository canchaRepository, UserRepository userRepository, EquipoRepository equipoRepository) {
        this.partidoRepository = partidoRepository;
        this.canchaRepository = canchaRepository;
        this.userRepository = userRepository;
        this.equipoRepository = equipoRepository;
    }

    public Optional<Partido> crearReserva(CrearPartidoRequestDTO dto) {
        Optional<Cancha> canchaOpt = canchaRepository.findById(dto.canchaId());
        Optional<User> organizadorOpt = userRepository.findById(dto.organizadorId());

        if (canchaOpt.isEmpty() || organizadorOpt.isEmpty()) {
            return Optional.empty();
        }

        Cancha cancha = canchaOpt.get();
        User organizador = organizadorOpt.get();

        LocalDate fecha = LocalDate.parse(dto.fecha());
        LocalTime horaInicio = LocalTime.parse(dto.horaInicio());
        LocalTime horaFin = LocalTime.parse(dto.horaFin());

        boolean ocupada = partidoRepository.existsByCanchaAndFechaAndHoraInicioAndHoraFin(
                cancha, fecha, horaInicio, horaFin);

        if (ocupada) return Optional.empty();

        Partido partido = new Partido(organizador);
        partido.setCancha(cancha);
        partido.setFecha(fecha);
        partido.setHoraInicio(horaInicio);
        partido.setHoraFin(horaFin);
        partido.setMinCantidadJugadores(dto.minJugadores());
        partido.setMaxCantidadJugadores(dto.maxJugadores());
        partido.setPartidoAbierto();

        return Optional.of(partidoRepository.save(partido));
    }

    public Optional<Partido> crearPartidoCerrado(CrearPartidoCerradoRequestDTO dto) {
        Optional<Cancha> canchaOpt = canchaRepository.findById(dto.canchaId());
        Optional<User> organizadorOpt = userRepository.findById(dto.organizadorId());
        Optional<Equipo> equipo1Opt = equipoRepository.findById(dto.equipo1Id());
        Optional<Equipo> equipo2Opt = equipoRepository.findByNombre(dto.equipo2Nombre());

        if (canchaOpt.isEmpty() || organizadorOpt.isEmpty() ||
                equipo1Opt.isEmpty() || equipo2Opt.isEmpty()) {
            return Optional.empty();
        }

        Cancha cancha = canchaOpt.get();
        User organizador = organizadorOpt.get();
        Equipo equipo1 = equipo1Opt.get();
        Equipo equipo2 = equipo2Opt.get();

        LocalDate fecha = LocalDate.parse(dto.fecha());
        LocalTime horaInicio = LocalTime.parse(dto.horaInicio());
        LocalTime horaFin = LocalTime.parse(dto.horaFin());

        boolean ocupada = partidoRepository.existsByCanchaAndFechaAndHoraInicioAndHoraFin(
                cancha, fecha, horaInicio, horaFin);

        if (ocupada) return Optional.empty();

        Partido partido = new Partido(organizador);
        partido.setCancha(cancha);
        partido.setFecha(fecha);
        partido.setHoraInicio(horaInicio);
        partido.setHoraFin(horaFin);
        partido.setPartidoCerrado();
        partido.setEquiposInscriptos(List.of(equipo1, equipo2));

        return Optional.of(partidoRepository.save(partido));
    }

    public List<PartidoAbiertoDTO> listarPartidosAbiertosConFiltros(String zona, LocalDate fecha) {
        List<Partido> partidos = partidoRepository.findByEsPartidoAbiertoTrue();

        return partidos.stream()
                .filter(p -> zona == null || (p.getCancha() != null && zona.equalsIgnoreCase(p.getCancha().getZona())))
                .filter(p -> fecha == null || fecha.equals(p.getFecha()))
                .filter(p -> p.getEstado() == EstadoPartido.PENDIENTE)
                .map(PartidoAbiertoDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public boolean inscribirseAPartido(Long partidoId, User user) {
        Optional<Partido> partidoOpt = partidoRepository.findById(partidoId);
        Optional<User> usuarioOpt = userRepository.findById(user.getId());

        if (partidoOpt.isEmpty() || usuarioOpt.isEmpty()) return false;

        Partido partido = partidoOpt.get();
        User jugador = usuarioOpt.get();

        if (partido.getJugadoresInscriptos().contains(jugador)) {
            return false;
        }
        if (partido.getJugadoresInscriptos().size() >= partido.getMaxJugadores()) {
            return false;
        }

        partido.getJugadoresInscriptos().add(jugador);
        partidoRepository.save(partido);

        return true;
    }

    @Transactional
    public boolean darseDeBaja(Long partidoId, User user) {
        Optional<Partido> partidoOpt = partidoRepository.findById(partidoId);
        Optional<User> usuarioOpt = userRepository.findById(user.getId());

        if (partidoOpt.isEmpty() || usuarioOpt.isEmpty()) return false;

        Partido partido = partidoOpt.get();
        User jugador = usuarioOpt.get();

        if (!partido.getJugadoresInscriptos().contains(jugador)) {
            return false;
        }

        partido.getJugadoresInscriptos().remove(jugador);
        partidoRepository.save(partido);

        return true;
    }

    @Transactional(readOnly = true)
    public boolean usuarioInscriptoEnPartido(Long partidoId, String username) {
        try {
            Optional<Partido> partidoOpt = partidoRepository.findById(partidoId);
            if (partidoOpt.isEmpty()) {
                return false;
            }

            Partido partido = partidoOpt.get();

            if (partido.getJugadoresInscriptos() == null) {
                return false;
            }

            int size = partido.getJugadoresInscriptos().size();

            if (size == 0) {
                return false;
            }

            return partido.getJugadoresInscriptos().stream()
                    .anyMatch(jugador ->
                            username.equals(jugador.getUsername()) ||
                                    username.equals(jugador.getEmail())
                    );

        } catch (Exception e) {
            System.err.println("Error en usuarioInscriptoEnPartido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Transactional(readOnly = true)
    public List<PartidoAbiertoDTO> obtenerPartidosAbiertos() {
        return partidoRepository.findAll()
                .stream()
                .filter(p -> p.isEsPartidoAbierto() && p.getEstado() == EstadoPartido.PENDIENTE)
                .map(PartidoAbiertoDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PartidoCerradoDTO> obtenerPartidosCerrados() {
        return partidoRepository.findAll()
                .stream()
                .filter(p -> !p.isEsPartidoAbierto() && p.getEstado() == EstadoPartido.PENDIENTE)
                .map(PartidoCerradoDTO::new)
                .collect(Collectors.toList());
    }

    public List<Equipo> obtenerEquiposDelUsuario(User user) {
        return equipoRepository.findByMiembro(user);
    }

    @Transactional
    public List<Partido> obtenerPartidosAbiertosPendientes() {
        return partidoRepository.findAll()
                .stream()
                .filter(p -> p.isEsPartidoAbierto() && p.getEstado() == EstadoPartido.PENDIENTE)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<Partido> obtenerPartidosConCupoDisponible() {
        return partidoRepository.findAll()
                .stream()
                .filter(p -> p.getJugadoresInscriptos().size() < p.getMaxJugadores() &&
                        p.getEstado() == EstadoPartido.PENDIENTE &&
                        p.isEsPartidoAbierto())
                .collect(Collectors.toList());
    }

    public List<Partido> partidosUsuarioInscripto(User user, List<Partido> partidos) {
        if (user == null || partidos == null) {
            return Collections.emptyList();
        }
        return partidos.stream()
                .filter(partido -> partido.getJugadoresInscriptos().stream()
                        .anyMatch(j -> j.getUsername().equals(user.getUsername())))
                .collect(Collectors.toList());
    }

    public List<Partido> obtenerTodos() {
        return partidoRepository.findAll();
    }

    @Transactional
    public boolean cancelarReserva(Long partidoId, String motivo) throws ItemNotFoundException {
        Partido partido = partidoRepository.findById(partidoId)
                .orElseThrow(() -> new ItemNotFoundException("Partido", partidoId));

        if (partido.getEstado() == EstadoPartido.CANCELADO) {
            return false;
        }

        if (partido.getEstado() == EstadoPartido.FINALIZADO) {
            return false;
        }

        partido.setEstado(EstadoPartido.CANCELADO);
        partidoRepository.save(partido);

        return true;
    }

    public boolean puedeSerCancelado(Long partidoId) {
        return partidoRepository.findById(partidoId)
                .map(partido -> partido.getEstado() != EstadoPartido.CANCELADO &&
                        partido.getEstado() != EstadoPartido.FINALIZADO)
                .orElse(false);
    }

    public void asignarEquipos(Long partidoId, List<EquipoDTO> equiposDTO, User user) {
        Partido partido = partidoRepository.findById(partidoId)
                .orElseThrow(() -> new RuntimeException("Partido no encontrado"));

        List<Equipo> equipos = new ArrayList<>();

        for (EquipoDTO dto : equiposDTO) {
            try {
                System.out.println("Procesando equipo: " + dto.getNombre());

                Equipo equipo = new Equipo();
                equipo.setNombre(dto.getNombre());
                equipo.setLogo(dto.getLogo());
                equipo.setColorPrincipal(dto.getColorPrincipal());
                equipo.setColorSecundario(dto.getColorSecundario());
                equipo.setNivel(dto.getNivel());
                equipo.setCreador(user);

                List<User> miembros = dto.getMiembrosEmails().stream()
                        .map(email -> {
                            System.out.println("Buscando user por email: " + email);
                            return userRepository.findByEmail(email)
                                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + email));
                        })
                        .collect(Collectors.toList());

                equipo.setMiembros(miembros);

                Equipo equipoGuardado = equipoRepository.save(equipo);
                equipos.add(equipoGuardado);
            } catch (Exception e) {
                System.err.println("Error al procesar equipo: " + dto.getNombre());
                e.printStackTrace();
                throw e;
            }
        }

        partido.setEquiposInscriptos(equipos);
        partido.setEstado(EstadoPartido.CONFIRMADO);
        partidoRepository.save(partido);
    }

    @Transactional
    public void eliminarPartidos(List<Partido> partidos) {
        if (partidos == null || partidos.isEmpty()) {
            return;
        }
        for (Partido partido : partidos) {
            partidoRepository.delete(partido);
        }
    }

}