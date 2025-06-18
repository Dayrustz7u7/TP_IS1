package ar.uba.fi.ingsoft1.todo_template.Repository;

import ar.uba.fi.ingsoft1.todo_template.Model.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CanchaRepository extends JpaRepository<Cancha, Long> {
    List<Cancha> findByZona(String zona);

    @Query("SELECT c FROM Cancha c WHERE (:zona IS NULL OR c.zona = :zona) AND (:tipoCesped IS NULL OR c.tipoCesped = :tipoCesped)")
    List<Cancha> findByZonaAndTipoCesped(@Param("zona") String zona, @Param("tipoCesped") String tipoCesped);

    List<Cancha> findByTechada(boolean techada);

    List<Cancha> findByTipoCesped(String tipoCesped);
    List<Cancha> findByZonaAndTechada(String zona, Boolean techada);
    List<Cancha> findByTipoCespedAndTechada(String tipoCesped, Boolean techada);
    List<Cancha> findByZonaAndTipoCespedAndTechada(String zona, String tipoCesped, Boolean techada);
}