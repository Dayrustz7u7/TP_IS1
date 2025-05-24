package ar.uba.fi.ingsoft1.todo_template.actors;

import ar.uba.fi.ingsoft1.todo_template.movies.Movie;
import ar.uba.fi.ingsoft1.todo_template.movies.MovieDTO;

import java.util.List;
import java.util.stream.Collectors;

public record ActorDTO(
        long id,
        String name,
        String description,
        List<MovieDTO> movies
) {
    public ActorDTO(Actor actor) {
        this(actor.getId(), actor.getName(), actor.getDescription(), actor.getMovies().stream().map(MovieDTO::new).toList());
    }
}

