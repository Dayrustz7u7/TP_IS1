package ar.uba.fi.ingsoft1.todo_template.movies;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.categories.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Optional;
import java.util.function.LongFunction;

public record MovieCreateDTO(
        @NotBlank @Size(min = 1, max = 100) String title,
        @Size(min = 1, max = 100) String description,
        @Positive Long categoryId
) {
    public Movie asMovie(LongFunction<Optional<Category>> getCategory) throws ItemNotFoundException {
        return this.asMovie(null, getCategory);
    }

    public Movie asMovie(Long id, LongFunction<Optional<Category>> getCategory) throws ItemNotFoundException {
        var category = categoryId == null
                ? null
                : getCategory.apply(categoryId).orElseThrow(() -> new ItemNotFoundException("category", categoryId));
        return new Movie(id, title, description, category);
    }
}