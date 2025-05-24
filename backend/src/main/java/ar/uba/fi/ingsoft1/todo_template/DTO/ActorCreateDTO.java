package ar.uba.fi.ingsoft1.todo_template.actors;

import ar.uba.fi.ingsoft1.todo_template.movies.Movie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.function.Function;

public record ActorCreateDTO(
        @NotBlank @Size(min = 1, max = 100) String name,
        @Size(max = 255) String description,
        List<Long> movieIds
) {

    public Actor asActor(Function<List<Long>, List<Movie>> getMoviesByIds) {
        List<Movie> movies = movieIds == null ? List.of() : getMoviesByIds.apply(movieIds);
        return new Actor(null, name, description, movies);
    }

    public Actor asActor(Long id, Function<List<Long>, List<Movie>> getMoviesByIds) {
        List<Movie> movies = movieIds == null ? List.of() : getMoviesByIds.apply(movieIds);
        return new Actor(id, name, description, movies);
    }
}
