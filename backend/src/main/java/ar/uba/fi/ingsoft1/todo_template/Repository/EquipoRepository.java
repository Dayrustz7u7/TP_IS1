package ar.uba.fi.ingsoft1.todo_template.Repository;
import ar.uba.fi.ingsoft1.todo_template.Model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
public interface EquipoRepository extends JpaRepository<Equipo, Long>{
    Optional<Equipo> findById(int id);
    Optional<Equipo> findByNombre(String nombre);
}*/

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    boolean existsByNombre(String nombre);
}

