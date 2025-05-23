package ar.uba.fi.ingsoft1.todo_template.actors;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.movies.MovieRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class ActorService {

    private final ActorRepository actorRepository;
    private final MovieRepository movieRepository;

    // Constructor con dependencias de ActorRepository y MovieRepository
    public ActorService(ActorRepository actorRepository, MovieRepository movieRepository) {
        this.actorRepository = actorRepository;
        this.movieRepository = movieRepository;
    }

    // Método para obtener todos los actores con paginación
    public Page<ActorDTO> getActors(Pageable pageable) {
        return actorRepository.findAll(pageable).map(ActorDTO::new);
    }

    // Método para obtener un actor por su id
    public ActorDTO getActor(long id) throws ItemNotFoundException {
        var actor = actorRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("actor", id));
        return new ActorDTO(actor);
    }

    // Método para crear un nuevo actor
    public ActorDTO createActor(ActorCreateDTO actorCreate) {
        var savedActor = actorRepository.save(
                actorCreate.asActor(movieIds -> movieRepository.findAllById(movieIds))
        );
        return new ActorDTO(savedActor);
    }

    // Método para actualizar un actor existente
    public Optional<ActorDTO> updateActor(long id, ActorCreateDTO actorCreate) {
        if (!actorRepository.existsById(id)) {
            return Optional.empty();
        }
        var updatedActor = actorRepository.save(
                actorCreate.asActor(id, movieIds -> movieRepository.findAllById(movieIds))
        );
        return Optional.of(new ActorDTO(updatedActor));
    }

    // Método para eliminar un actor por su id
    public void deleteActor(long id) {
        actorRepository.deleteById(id);
    }
}


