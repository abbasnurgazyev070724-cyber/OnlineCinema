package cinema.repository;

import cinema.model.Movie;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class JdbcMovieRepository implements MovieRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcMovieRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Movie> getAllMovies() {
        String sql = "SELECT * FROM movies ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Movie.class));
    }

    @Override
    public Movie getMovieById(int id) {
        String sql = "SELECT * FROM movies WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Movie.class), id);
    }

    @Override
    public void addMovie(Movie movie) {
        String sql = "INSERT INTO movies(title, genre, release_year, rating, price, clip) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, movie.getTitle(), movie.getGenre(), movie.getReleaseYear(),
                movie.getRating(), movie.getPrice(), movie.getClip());
    }

    @Override
    public void updateMovie(int id, Movie movie) {
        String sql = "UPDATE movies SET title=?, genre=?, release_year=?, rating=?, price=?, clip=? WHERE id=?";
        jdbcTemplate.update(sql, movie.getTitle(), movie.getGenre(), movie.getReleaseYear(),
                movie.getRating(), movie.getPrice(), movie.getClip(), id);
    }

    @Override
    public void deleteMovie(int id) {
        jdbcTemplate.update("DELETE FROM movies WHERE id = ?", id);
    }

    @Override
    public void buyMovie(String viewer, int id) {
        jdbcTemplate.update("INSERT INTO purchases(viewer, movie_id) VALUES (?, ?)", viewer, id);
    }

    @Override
    public List<Movie> getMyMovies(String viewer) {
        String sql = "SELECT movies.* FROM movies JOIN purchases ON movies.id = purchases.movie_id WHERE viewer = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Movie.class), viewer);
    }
}
