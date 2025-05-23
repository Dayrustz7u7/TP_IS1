package ar.uba.fi.ingsoft1.todo_template.movies;

import ar.uba.fi.ingsoft1.todo_template.actors.Actor;
import ar.uba.fi.ingsoft1.todo_template.categories.CategoryDTO;

import java.util.List;

public record MovieDTO(
        long id,
        String title,
        String description,
        CategoryDTO category
) {
    public MovieDTO(Movie movie) {
        this(movie.getId(), movie.getTitle(), movie.getDescription(), new CategoryDTO(movie.getCategory()));
    }
}