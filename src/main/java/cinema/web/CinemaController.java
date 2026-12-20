package cinema.web;

import cinema.domain.Movie;
import cinema.domain.Purchase;
import cinema.service.CinemaService;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CinemaController {
    private final CinemaService service;

    public CinemaController(CinemaService service) {
        this.service = service;
    }

    @GetMapping("/session")
    public Map<String, Object> session(Authentication user, CsrfToken csrf) {
        return Map.of("login", user == null ? "" : user.getName(),
            "admin", user != null && user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")),
            "token", csrf.getToken());
    }

    @GetMapping("/genres")
    public List<String> genres() { return service.genres(); }

    @GetMapping("/movies")
    public List<Movie> catalog() { return service.catalog(); }

    @GetMapping("/movies/{id}")
    public Movie details(@PathVariable long id) { return service.get(id); }

    @GetMapping("/library")
    public List<Purchase> library(Authentication user) { return service.history(user.getName()); }

    @PostMapping("/library/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public void buy(Authentication user, @PathVariable long id) {
        service.buy(user.getName(), id);
    }

    @GetMapping(value = "/library/{id}/video", produces = "video/mp4")
    public ResponseEntity<ClassPathResource> play(Authentication user, @PathVariable long id) {
        int clip = service.playableClip(user.getName(), id);
        return ResponseEntity.ok().body(new ClassPathResource("films/" + clip + ".mp4"));
    }

    @PostMapping("/admin/movies")
    @ResponseStatus(HttpStatus.CREATED)
    public Movie add(@RequestBody Movie input) { return service.save(null, input); }

    @PutMapping("/admin/movies/{id}")
    public Movie edit(@PathVariable long id, @RequestBody Movie input) {
        return service.save(id, input);
    }

    @DeleteMapping("/admin/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable long id) { service.delete(id); }
}
