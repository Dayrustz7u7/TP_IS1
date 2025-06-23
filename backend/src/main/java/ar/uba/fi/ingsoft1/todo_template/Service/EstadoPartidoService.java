package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class EstadoPartidoService {

    private final PartidoRepository partidoRepository;

    public EstadoPartidoService(PartidoRepository partidoRepository) {
        this.partidoRepository = partidoRepository;
    }

    @Scheduled(cron = "0 * * * * *") // cada minuto en el 0, se puede cambiar a cada hora.
    @Transactional
    public void actualizarEstadosPartidos() {
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = LocalTime.now();

        List<Partido> partidos = partidoRepository.findByEstadoIn(List.of(EstadoPartido.PENDIENTE, EstadoPartido.CONFIRMADO));

        for (Partido partido : partidos) {
            if (partido.getFecha().isBefore(hoy) ||
                    (partido.getFecha().isEqual(hoy) && partido.getHoraFin() != null && partido.getHoraFin().isBefore(ahora))) {
                partido.setEstado(EstadoPartido.FINALIZADO);
            }
        }
    }
}
