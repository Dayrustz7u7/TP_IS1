package ar.uba.fi.ingsoft1.todo_template.categories;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
@Tag(name = "Categories")
class CategoryRestController {

    private final CategoryService categoryService;

    @Autowired
    CategoryRestController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get a list of categories")
    @ResponseStatus(HttpStatus.OK)
    Page<CategoryDTO> getCategories(
            @Valid @ParameterObject Pageable pageable
    ) throws MethodArgumentNotValidException {
        return categoryService.getCategories(pageable);
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get a category by its id")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "404", description = "Category not found", content = @Content)
    CategoryDTO getCategory(
            @Valid @PathVariable @Positive long id
    ) throws MethodArgumentNotValidException, ItemNotFoundException {
        return categoryService.getCategory(id)
                .orElseThrow(() -> new ItemNotFoundException("Category", id));
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new category")
    @ResponseStatus(HttpStatus.CREATED)
    CategoryDTO createCategory(
            @Valid @RequestBody CategoryCreateDTO categoryCreate
    ) throws MethodArgumentNotValidException {
        return categoryService.createCategory(categoryCreate);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update a category")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "404", description = "Category not found", content = @Content)
    ResponseEntity<CategoryDTO> putCategory(
            @Valid @PathVariable @Positive long id,
            @Valid @RequestBody CategoryCreateDTO categoryCreate
    ) throws MethodArgumentNotValidException {
        return categoryService.updateCategory(id, categoryCreate)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping(value = "/{id}")
    @Operation(summary = "Delete a category")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCategory(
            @Valid @PathVariable @Positive long id
    ) throws MethodArgumentNotValidException {
        categoryService.deleteCategory(id);
    }
}
