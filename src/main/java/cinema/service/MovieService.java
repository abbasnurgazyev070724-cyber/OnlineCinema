package cinema.service;

import cinema.model.Movie;
import cinema.repository.MovieRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.Year;

@Service
public class MovieService {
    private final MovieRepository repository;

    public MovieService(MovieRepository repository) {
        this.repository = repository;
    }

    public List<Movie> getAllMovies() {
        return repository.getAllMovies();
    }

    public Movie getMovieById(int id) {
        try {
            return repository.getMovieById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new MovieException("Фильм не найден");
        }
    }

    private void checkMovie(Movie movie) {
        if (movie.getTitle().isBlank() || movie.getGenre().isBlank()) {
            throw new MovieException("Введите название и жанр");
        }
        if (movie.getPrice() <= 0) {
            throw new MovieException("Цена должна быть больше нуля");
        }
        if (movie.getRating() < 0 || movie.getRating() > 10) {
            throw new MovieException("Рейтинг должен быть от 0 до 10");
        }
        if (movie.getReleaseYear() < 1888 || movie.getReleaseYear() > Year.now().getValue()) {
            throw new MovieException("Проверьте год выпуска");
        }
        if (movie.getClip() < 1 || movie.getClip() > 6) {
            throw new MovieException("Выберите ролик от 1 до 6");
        }
    }

    public void saveMovie(Movie movie) {
        checkMovie(movie);
        try {
            // У нового фильма ещё нет номера в базе.
            if (movie.getId() == 0) {
                repository.addMovie(movie);
            } else {
                repository.updateMovie(movie.getId(), movie);
            }
        } catch (DuplicateKeyException e) {
            throw new MovieException("Такой фильм за этот год уже есть");
        }
    }

    public void deleteMovie(int id) {
        try {
            repository.deleteMovie(id);
        } catch (DataIntegrityViolationException e) {
            throw new MovieException("Купленный фильм нельзя удалить");
        }
    }

    public void buyMovie(String viewer, int id) {
        getMovieById(id);
        try {
            repository.buyMovie(viewer, id);
        } catch (DuplicateKeyException e) {
            throw new MovieException("Вы уже купили этот фильм");
        }
    }

    public List<Movie> getMyMovies(String viewer) {
        return repository.getMyMovies(viewer);
    }

    public int getClip(String viewer, int id) {
        for (Movie movie : getMyMovies(viewer)) {
            if (movie.getId() == id) {
                return movie.getClip();
            }
        }
        throw new MovieException("Сначала купите фильм");
    }
}
