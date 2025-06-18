package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.CanchaDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.*;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.ComentarioCanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CanchaService {

    @Autowired
    private CanchaRepository canchaRepository;
    @Autowired
    private PartidoRepository partidoRepository;
    public List<Cancha> obtenerTodasLasCanchas() {
        return canchaRepository.findAll();
    }

    public List<Cancha> obtenerCanchasPorFiltros(String zona, String tipoCesped, Boolean techada) {
        List<Cancha> resultado;

        if (zona != null && tipoCesped != null && techada != null) {
            resultado = canchaRepository.findByZonaAndTipoCespedAndTechada(zona, tipoCesped, techada);
        } else if (zona != null && tipoCesped != null) {
            resultado = canchaRepository.findByZonaAndTipoCesped(zona, tipoCesped);
        } else if (zona != null && techada != null) {
            resultado = canchaRepository.findByZonaAndTechada(zona, techada);
        } else if (tipoCesped != null && techada != null) {
            resultado = canchaRepository.findByTipoCespedAndTechada(tipoCesped, techada);
        } else if (zona != null) {
            resultado = canchaRepository.findByZona(zona);
        } else if (tipoCesped != null) {
            resultado = canchaRepository.findByTipoCesped(tipoCesped);
        } else if (techada != null) {
            resultado = canchaRepository.findByTechada(techada);
        } else {
            resultado = canchaRepository.findAll();
        }

        return resultado.stream()
                .filter(Cancha::isActiva)
                .collect(Collectors.toList());
    }

    public Optional<Cancha> obtenerCanchaPorId(Long id) {
        return canchaRepository.findById(id);
    }

    @Autowired
    private CanchaValidationService validationService;

    @Transactional
    public Cancha editarCancha(Long id, CanchaDTO canchaDTO) throws ItemNotFoundException, CanchaEditException {
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Cancha", id));

        validationService.validarEdicionCancha(id, canchaDTO);

        if (tieneReservasFuturas(cancha)) {
            throw new CanchaEditException("No se puede editar la cancha porque tiene reservas futuras confirmadas");
        }

        cancha.setNombre(canchaDTO.getNombre().trim());
        cancha.setZona(canchaDTO.getZona());
        cancha.setTipoCesped(canchaDTO.getTipoCesped());
        cancha.setTechada(canchaDTO.isTechada());
        cancha.setUbicacion(canchaDTO.getUbicacion().trim());
        cancha.setDescripcion(canchaDTO.getDescripcion());
        cancha.setFotoUrl(canchaDTO.getFotoUrl());
        cancha.setIluminacion(canchaDTO.isIluminacion());

        return canchaRepository.save(cancha);
    }

    private boolean tieneReservasFuturas(Cancha cancha) {
        LocalDate hoy = LocalDate.now();
        List<Partido> reservasFuturas = partidoRepository.findReservasFuturas(hoy, EstadoPartido.CANCELADO);

        return reservasFuturas.stream()
                .anyMatch(partido -> partido.getCancha().getId().equals(cancha.getId()));
    }
    @Transactional
    public Cancha cambiarEstadoCancha(Long id, boolean activa) throws ItemNotFoundException, CanchaEditException {
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Cancha", id));

        if (!activa && tieneReservasFuturas(cancha)) {
            throw new CanchaEditException("No se puede desactivar la cancha porque tiene reservas futuras confirmadas");
        }

        cancha.setActiva(activa);
        return canchaRepository.save(cancha);
    }

    @Transactional
    public void eliminarCancha(Long id) throws ItemNotFoundException, CanchaEditException {
        Cancha cancha = canchaRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Cancha", id));

        if (tieneReservasFuturas(cancha)) {
            throw new CanchaEditException("No se puede eliminar la cancha porque tiene reservas futuras confirmadas.");
        }

        canchaRepository.delete(cancha);
    }

    @Transactional(readOnly = true)
    public String calcularEstadoReservas(Long canchaId) {
        try {
            LocalDate hoy = LocalDate.now();
            LocalDate manana = hoy.plusDays(1);
            LocalDate finSemana = hoy.plusDays(7);

            long reservasHoy = partidoRepository.countReservasPorCanchaYFecha(
                    canchaId, hoy, EstadoPartido.CANCELADO);

            if (reservasHoy > 0) {
                return String.format("Hoy: %d reserva%s", reservasHoy, reservasHoy > 1 ? "s" : "");
            }

            long reservasManana = partidoRepository.countReservasPorCanchaYFecha(
                    canchaId, manana, EstadoPartido.CANCELADO);

            if (reservasManana > 0) {
                return String.format("Mañana: %d reserva%s", reservasManana, reservasManana > 1 ? "s" : "");
            }

            long reservasSemana = partidoRepository.countReservasPorCanchaYRango(
                    canchaId, hoy.plusDays(2), finSemana, EstadoPartido.CANCELADO);

            if (reservasSemana > 0) {
                return String.format("Esta semana: %d reserva%s", reservasSemana, reservasSemana > 1 ? "s" : "");
            }

            return "Sin reservas próximas";

        } catch (Exception e) {
            System.err.println("Error calculando reservas para cancha " + canchaId + ": " + e.getMessage());
            return "Estado no disponible";
        }
    }
}