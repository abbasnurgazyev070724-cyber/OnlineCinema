package cinema.service;

import cinema.domain.Movie;
import cinema.domain.Purchase;
import cinema.repository.CinemaRepository;
import static cinema.service.CinemaException.Reason.*;
import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CinemaService {
    private final CinemaRepository repository;

    public CinemaService(CinemaRepository repository) {
        this.repository = repository;
    }

    public List<Movie> catalog() { return repository.catalog(); }
    public List<String> genres() { return repository.genres(); }
    public List<Purchase> history(String viewer) { return repository.history(viewer); }

    public Movie get(long id) {
        return repository.find(id).orElseThrow(() -> new CinemaException(MISSING, "Фильм не найден"));
    }

    @Transactional
    public Movie save(Long id, Movie input) {
        if (id != null) get(id);
        validate(input);
        Movie movie = new Movie(id, input.title().strip(), input.year(), input.rating(),
            input.price(), input.synopsis().strip(), input.clip(), input.genres());
        try {
            if (id == null) return get(repository.create(movie));
            repository.update(movie);
            return get(id);
        } catch (DuplicateKeyException e) {
            throw new CinemaException(CONFLICT, "Такой фильм за этот год уже есть");
        }
    }

    private void validate(Movie m) {
        if (m.title() == null || m.title().isBlank() || m.title().length() > 90)
            throw new CinemaException(INVALID, "Введите название до 90 символов");
        if (m.synopsis() == null || m.synopsis().isBlank() || m.synopsis().length() > 400)
            throw new CinemaException(INVALID, "Введите описание до 400 символов");
        if (m.year() < 1888 || m.year() > Year.now().getValue())
            throw new CinemaException(INVALID, "Проверьте год выпуска");
        if (m.rating() == null || m.rating().signum() < 0 ||
                m.rating().compareTo(BigDecimal.TEN) > 0 || m.rating().scale() > 1)
            throw new CinemaException(INVALID, "Рейтинг от 0 до 10 с шагом 0,1");
        if (m.price() < 1 || m.price() > 50000)
            throw new CinemaException(INVALID, "Цена от 1 до 50 000 ₸");
        if (m.clip() < 1 || m.clip() > 6)
            throw new CinemaException(INVALID, "Выберите ролик");
        if (m.genres().isEmpty() || !genres().containsAll(m.genres()))
            throw new CinemaException(INVALID, "Выберите хотя бы один жанр из списка");
    }

    @Transactional
    public void delete(long id) {
        get(id);
        try {
            repository.delete(id);
        } catch (DataIntegrityViolationException e) {
            throw new CinemaException(CONFLICT, "Зрители уже купили фильм. Удаление недоступно");
        }
    }

    @Transactional
    public void buy(String viewer, long id) {
        get(id);
        try {
            repository.purchase(viewer, id);
        } catch (DuplicateKeyException e) {
            throw new CinemaException(CONFLICT, "Фильм уже в вашей коллекции");
        }
    }

    public int playableClip(String viewer, long id) {
        Movie movie = get(id);
        if (history(viewer).stream().noneMatch(p -> p.movieId() == id))
            throw new CinemaException(FORBIDDEN, "Сначала купите фильм");
        return movie.clip();
    }
}
