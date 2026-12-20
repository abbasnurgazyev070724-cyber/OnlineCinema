package cinema;

import cinema.domain.Movie;
import cinema.service.CinemaException;
import cinema.service.CinemaService;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static cinema.service.CinemaException.Reason.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:tests")
@Transactional
class CinemaTests {
    @Autowired CinemaService cinema;

    private Movie sample(int price) {
        return new Movie(null, "Рассвет", 2020, BigDecimal.TEN, price,
            "Утро над городом", 3, Set.of("Драма", "Артхаус"));
    }

    @Test void fullCrud() {
        Movie added = cinema.save(null, sample(250));
        assertEquals(sample(250).genres(), added.genres());
        cinema.save(added.id(), sample(450));
        assertEquals(450, cinema.get(added.id()).price());
        cinema.delete(added.id());
        assertEquals(MISSING, assertThrows(CinemaException.class,
            () -> cinema.get(added.id())).reason());
    }

    @Test void invalidPrice() {
        assertEquals(INVALID, assertThrows(CinemaException.class,
            () -> cinema.save(null, sample(-1))).reason());
    }

    @Test void duplicateFilm() {
        cinema.save(null, sample(100));
        assertThrows(CinemaException.class, () -> cinema.save(null, sample(200)));
    }

    @Test void priceHistoryAndAccess() {
        long id = cinema.save(null, sample(200)).id();
        cinema.buy("viewer", id);
        cinema.save(id, sample(500));
        assertEquals(200, cinema.history("viewer").getFirst().paid());
        assertEquals(3, cinema.playableClip("viewer", id));
        assertEquals(FORBIDDEN, assertThrows(CinemaException.class,
            () -> cinema.playableClip("guest", id)).reason());
    }

    @Test void noDoubleCharge() {
        cinema.buy("viewer", 1);
        assertEquals(CONFLICT, assertThrows(CinemaException.class,
            () -> cinema.buy("viewer", 1)).reason());
    }

    @Test void protectPurchasedMovie() {
        cinema.buy("viewer", 2);
        assertEquals(CONFLICT, assertThrows(CinemaException.class, () -> cinema.delete(2)).reason());
    }
}
