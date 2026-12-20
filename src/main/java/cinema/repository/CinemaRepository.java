package cinema.repository;

import cinema.domain.Movie;
import cinema.domain.Purchase;
import java.util.List;
import java.util.Optional;

public interface CinemaRepository {
    List<Movie> catalog();
    Optional<Movie> find(long id);
    List<String> genres();
    long create(Movie movie);
    void update(Movie movie);
    void delete(long id);
    void purchase(String viewer, long movieId);
    List<Purchase> history(String viewer);
}
