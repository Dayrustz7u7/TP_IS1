package ar.uba.fi.ingsoft1.todo_template.categories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Autowired
    CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    Page<CategoryDTO> getCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable).map(CategoryDTO::new);
    }

    Optional<CategoryDTO> getCategory(long id) {
        return categoryRepository.findById(id).map(CategoryDTO::new);
    }

    CategoryDTO createCategory(CategoryCreateDTO categoryCreate) {
        return new CategoryDTO(categoryRepository.save(categoryCreate.asCategory()));
    }

    Optional<CategoryDTO> updateCategory(long id, CategoryCreateDTO categoryCreate) {
        if (!categoryRepository.existsById(id)) {
            return Optional.empty();
        }
        var saved = categoryRepository.save(categoryCreate.asCategory(id));
        return Optional.of(new CategoryDTO(saved));
    }

    void deleteCategory(long id) {
        categoryRepository.deleteById(id);
    }
}