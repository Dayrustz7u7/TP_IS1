package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Long> {

    List<Partido> findByEsPartidoAbiertoTrue();

    Optional<Partido> findById(Long id);

    List<Partido> findByCanchaAndFecha(Cancha cancha, LocalDate fecha);

    // Verificar si hay partidos ocupando esa franja horaria
    boolean existsByCanchaAndFechaAndHoraInicio(Cancha cancha, LocalDate fecha, LocalTime horaInicio);

    // Buscar partidos creados por un organizador
    List<Partido> findByOrganizador(User organizador);

    // Buscar jugadores inscriptos
    List<Partido> findByJugadoresInscriptos(User jugador);


    boolean existsByCanchaAndFechaAfterAndEstadoNot(Cancha cancha, LocalDate fecha, EstadoPartido estado);

}
