package cinema.domain;

import java.math.BigDecimal;
import java.util.Set;

public record Movie(Long id, String title, int year, BigDecimal rating,
                    int price, String synopsis, int clip, Set<String> genres) {
    public Movie {
        genres = genres == null ? Set.of() : Set.copyOf(genres);
    }
}
