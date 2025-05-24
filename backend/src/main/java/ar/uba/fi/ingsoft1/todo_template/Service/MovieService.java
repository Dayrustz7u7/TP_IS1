package ar.uba.fi.ingsoft1.todo_template.movies;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.categories.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
class MovieService {

    private final MovieRepository movieRepository;
    private final CategoryRepository categoryRepository;

    MovieService(MovieRepository movieRepository, CategoryRepository categoryRepository) {
        this.movieRepository = movieRepository;
        this.categoryRepository = categoryRepository;
    }

    Page<MovieDTO> getMovies(Pageable pageable) {
        return movieRepository.findAll(pageable).map(MovieDTO::new);
    }

    MovieDTO getMovie(long id) throws ItemNotFoundException {
        var movie = movieRepository.findById(id).orElseThrow(() -> new ItemNotFoundException("movie", id));
        return new MovieDTO(movie);
    }

    MovieDTO createMovie(MovieCreateDTO movieCreate) throws ItemNotFoundException {
        return new MovieDTO(movieRepository.save(movieCreate.asMovie(categoryRepository::findById)));
    }

    Optional<MovieDTO> updateMovie(long id, MovieCreateDTO movieCreate) throws ItemNotFoundException {
        if (!movieRepository.existsById(id)) {
            return Optional.empty();
        }
        var saved = movieRepository.save(movieCreate.asMovie(id, categoryRepository::findById));
        return Optional.of(new MovieDTO(saved));
    }

    void deleteMovie(long id) {
        movieRepository.deleteById(id);
    }
}