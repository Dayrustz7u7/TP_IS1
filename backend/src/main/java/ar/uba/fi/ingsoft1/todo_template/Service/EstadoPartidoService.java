package ar.uba.fi.ingsoft1.todo_template.Service;

import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Repository.EquipoRepository;
import ar.uba.fi.ingsoft1.todo_template.Repository.PartidoRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EstadoPartidoService {

    private final PartidoRepository partidoRepository;
    private final EquipoRepository equipoRepository;

    public EstadoPartidoService(PartidoRepository partidoRepository, EquipoRepository equipoRepository) {
        this.partidoRepository = partidoRepository;
        this.equipoRepository = equipoRepository;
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

                if (partido.isEsPartidoAbierto()) {
                    limpiarEquiposTemporales(partido);
                }

                partido.setEstado(EstadoPartido.FINALIZADO);
                partidoRepository.save(partido);
            }
        }
    }

    @Transactional
    public void limpiarEquiposTemporales(Partido partido) {
        if (partido.getEquiposInscriptos() != null && !partido.getEquiposInscriptos().isEmpty()) {

            List<Equipo> equiposABorrar = new ArrayList<>();

            partido.getEquiposInscriptos().forEach(equipo -> {
                if (equipo.getNombre().contains("Equipo A" + partido.getId()) ||
                        equipo.getNombre().contains("Equipo B" + partido.getId())) {

                    if (equipo.getMiembros() != null) {
                        equipo.getMiembros().clear();
                        equipoRepository.save(equipo);
                    }

                    equiposABorrar.add(equipo);
                }
            });

            partido.getEquiposInscriptos().removeAll(equiposABorrar);

            equiposABorrar.forEach(equipo -> {
                equipoRepository.delete(equipo);
            });

        }
    }
}