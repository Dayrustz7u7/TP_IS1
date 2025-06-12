package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.DTO.EstadisticasOcupacionDTO;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Repository.CanchaRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EstadisticasService {

    @Autowired
    private CanchaRepository canchaRepository;

    @Autowired
    private PartidoRepository partidoRepository;

    @Autowired
    private HorarioService horarioService;

    public List<EstadisticasOcupacionDTO> obtenerEstadisticasPorFecha(LocalDate fecha) {
        List<Cancha> canchas = canchaRepository.findAll().stream()
                .filter(Cancha::isActiva)
                .collect(Collectors.toList());

        return canchas.stream()
                .map(cancha -> calcularEstadisticasCancha(cancha, fecha))
                .collect(Collectors.toList());
    }

    public List<EstadisticasOcupacionDTO> obtenerEstadisticasPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Cancha> canchas = canchaRepository.findAll().stream()
                .filter(Cancha::isActiva)
                .collect(Collectors.toList());

        return canchas.stream()
                .map(cancha -> calcularEstadisticasCanchaRango(cancha, fechaInicio, fechaFin))
                .collect(Collectors.toList());
    }

    private EstadisticasOcupacionDTO calcularEstadisticasCancha(Cancha cancha, LocalDate fecha) {
        List<String> horariosDisponibles = horarioService.generarHorariosDisponibles(
                cancha.getHoraApertura(), cancha.getHoraCierre());
        int totalSlots = horariosDisponibles.size();

        long reservasConfirmadas = partidoRepository.countByCanchaAndFechaAndEstado(
                cancha, fecha, EstadoPartido.CONFIRMADO);
        long reservasPendientes = partidoRepository.countByCanchaAndFechaAndEstado(
                cancha, fecha, EstadoPartido.PENDIENTE);
        long reservasCanceladas = partidoRepository.countByCanchaAndFechaAndEstado(
                cancha, fecha, EstadoPartido.CANCELADO);

        int slotsOcupados = (int) (reservasConfirmadas + reservasPendientes);

        return new EstadisticasOcupacionDTO(
                cancha.getId(),
                cancha.getNombre(),
                fecha,
                totalSlots,
                slotsOcupados,
                (int) reservasConfirmadas,
                (int) reservasPendientes,
                (int) reservasCanceladas
        );
    }

    private EstadisticasOcupacionDTO calcularEstadisticasCanchaRango(Cancha cancha, LocalDate fechaInicio, LocalDate fechaFin) {
        List<String> horariosDisponibles = horarioService.generarHorariosDisponibles(
                cancha.getHoraApertura(), cancha.getHoraCierre());

        long diasEnRango = fechaInicio.datesUntil(fechaFin.plusDays(1)).count();
        int totalSlots = horariosDisponibles.size() * (int) diasEnRango;

        var partidos = partidoRepository.findByCanchaAndFechaBetween(cancha, fechaInicio, fechaFin);

        long reservasConfirmadas = partidos.stream()
                .filter(p -> p.getEstado() == EstadoPartido.CONFIRMADO)
                .count();
        long reservasPendientes = partidos.stream()
                .filter(p -> p.getEstado() == EstadoPartido.PENDIENTE)
                .count();
        long reservasCanceladas = partidos.stream()
                .filter(p -> p.getEstado() == EstadoPartido.CANCELADO)
                .count();

        int slotsOcupados = (int) (reservasConfirmadas + reservasPendientes);

        return new EstadisticasOcupacionDTO(
                cancha.getId(),
                cancha.getNombre(),
                fechaInicio,
                totalSlots,
                slotsOcupados,
                (int) reservasConfirmadas,
                (int) reservasPendientes,
                (int) reservasCanceladas
        );
    }
}