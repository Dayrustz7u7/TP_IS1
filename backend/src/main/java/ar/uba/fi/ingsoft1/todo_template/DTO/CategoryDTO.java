package ar.uba.fi.ingsoft1.todo_template.categories;

public record CategoryDTO(
        long id,
        String name,
        String description
) {
    public CategoryDTO(Category category) {
        this(category.getId(), category.getName(), category.getDescription());
    }
}