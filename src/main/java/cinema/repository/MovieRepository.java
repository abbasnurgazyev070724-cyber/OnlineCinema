package cinema.repository;

import cinema.model.Movie;
import java.util.List;

public interface MovieRepository {
    List<Movie> getAllMovies();
    Movie getMovieById(int id);
    void addMovie(Movie movie);
    void updateMovie(int id, Movie movie);
    void deleteMovie(int id);
    void buyMovie(String viewer, int id);
    List<Movie> getMyMovies(String viewer);
}
