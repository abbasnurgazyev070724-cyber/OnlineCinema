package cinema.repository;

import cinema.domain.Movie;
import cinema.domain.Purchase;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCinemaRepository implements CinemaRepository {
    private final JdbcTemplate db;
    private static final String SELECT = """
        SELECT m.*, (SELECT LISTAGG(genre, ',') WITHIN GROUP (ORDER BY genre)
                     FROM movie_genres g WHERE g.movie_id=m.id) AS genres
        FROM movies m
        """;
    private static final RowMapper<Movie> MOVIE = (rs, row) -> new Movie(
        rs.getLong("id"), rs.getString("title"), rs.getInt("release_year"),
        rs.getBigDecimal("rating"), rs.getInt("price"), rs.getString("synopsis"),
        rs.getInt("clip"), Set.of(rs.getString("genres").split(",")));

    public JdbcCinemaRepository(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public List<Movie> catalog() {
        return db.query(SELECT + " ORDER BY m.id", MOVIE);
    }

    @Override
    public Optional<Movie> find(long id) {
        return db.query(SELECT + " WHERE m.id=?", MOVIE, id).stream().findFirst();
    }

    @Override
    public List<String> genres() {
        return db.queryForList("SELECT name FROM genres ORDER BY name", String.class);
    }

    @Override
    public long create(Movie movie) {
        long id = db.queryForObject("""
            SELECT id FROM FINAL TABLE (
              INSERT INTO movies(title,release_year,rating,price,synopsis,clip)
              VALUES(?,?,?,?,?,?))
            """, Long.class, movie.title(), movie.year(), movie.rating(),
            movie.price(), movie.synopsis(), movie.clip());
        linkGenres(id, movie.genres());
        return id;
    }

    private void linkGenres(long id, Set<String> genres) {
        for (String genre : genres) {
            db.update("INSERT INTO movie_genres VALUES (?,?)", id, genre);
        }
    }

    @Override
    public void update(Movie movie) {
        db.update("""
            UPDATE movies SET title=?, release_year=?, rating=?, price=?, synopsis=?, clip=?
            WHERE id=?
            """, movie.title(), movie.year(), movie.rating(), movie.price(),
            movie.synopsis(), movie.clip(), movie.id());
        db.update("DELETE FROM movie_genres WHERE movie_id=?", movie.id());
        linkGenres(movie.id(), movie.genres());
    }

    @Override
    public void delete(long id) {
        db.update("DELETE FROM movies WHERE id=?", id);
    }

    @Override
    public void purchase(String viewer, long movieId) {
        db.update("""
            INSERT INTO purchases(viewer,movie_id,paid)
            SELECT ?,id,price FROM movies WHERE id=?
            """, viewer, movieId);
    }

    @Override
    public List<Purchase> history(String viewer) {
        return db.query("SELECT * FROM purchases WHERE viewer=? ORDER BY bought_at DESC",
            (rs, row) -> new Purchase(viewer, rs.getLong("movie_id"), rs.getInt("paid"),
                rs.getTimestamp("bought_at").toLocalDateTime()), viewer);
    }
}
