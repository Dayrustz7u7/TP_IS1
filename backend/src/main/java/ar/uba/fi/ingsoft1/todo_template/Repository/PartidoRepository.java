package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.Partido;
import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import ar.uba.fi.ingsoft1.todo_template.Model.EstadoPartido;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Long> {

    List<Partido> findByEsPartidoAbiertoTrue();

    Optional<Partido> findById(Long id);

    List<Partido> findByCanchaAndFecha(Cancha cancha, LocalDate fecha);

    boolean existsByCanchaAndFechaAndHoraInicioAndHoraFin(Cancha cancha, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin);

    List<Partido> findByOrganizador(User organizador);

    List<Partido> findByJugadoresInscriptos(User jugador);

    @Query("SELECT p FROM Partido p WHERE p.cancha = :cancha AND p.fecha BETWEEN :fechaInicio AND :fechaFin")
    List<Partido> findByCanchaAndFechaBetween(@Param("cancha") Cancha cancha,
                                              @Param("fechaInicio") LocalDate fechaInicio,
                                              @Param("fechaFin") LocalDate fechaFin);

    @Query("SELECT COUNT(p) FROM Partido p WHERE p.cancha = :cancha AND p.fecha = :fecha AND p.estado = :estado")
    long countByCanchaAndFechaAndEstado(@Param("cancha") Cancha cancha,
                                        @Param("fecha") LocalDate fecha,
                                        @Param("estado") EstadoPartido estado);

    @Query("SELECT p FROM Partido p WHERE p.estado != :estadoCancelado AND p.fecha >= :fecha")
    List<Partido> findReservasFuturas(@Param("fecha") LocalDate fecha, @Param("estadoCancelado") EstadoPartido estadoCancelado);

    List<Partido> findByEstado(EstadoPartido estado);
    boolean existsByCanchaAndFechaAfterAndEstadoNot(Cancha cancha, LocalDate fecha, EstadoPartido estado);
    @Query("SELECT COUNT(p) FROM Partido p WHERE p.cancha.id = :canchaId AND p.fecha = :fecha AND p.estado != :estadoCancelado")
    long countReservasPorCanchaYFecha(@Param("canchaId") Long canchaId,
                                      @Param("fecha") LocalDate fecha,
                                      @Param("estadoCancelado") EstadoPartido estadoCancelado);
    List<Partido> findByEstadoIn(List<EstadoPartido> estados);
    @Query("SELECT p FROM Partido p JOIN p.jugadoresInscriptos j WHERE j = :user AND p.estado = :estado")
    List<Partido> findByEstadoAndByJugador(@Param("user") User user, @Param("estado") EstadoPartido estado);

    @Query("SELECT COUNT(p) FROM Partido p WHERE p.cancha.id = :canchaId AND p.fecha BETWEEN :fechaInicio AND :fechaFin AND p.estado != :estadoCancelado")
    long countReservasPorCanchaYRango(@Param("canchaId") Long canchaId,
                                      @Param("fechaInicio") LocalDate fechaInicio,
                                      @Param("fechaFin") LocalDate fechaFin,
                                      @Param("estadoCancelado") EstadoPartido estadoCancelado);
    @Modifying
    @Transactional
    @Query("DELETE FROM Partido p WHERE p.cancha.id = :canchaId")
    void deleteByCanchaId(@Param("canchaId") Long canchaId);
}
