package cinema.controller;

import cinema.model.Movie;
import cinema.service.MovieException;
import cinema.service.MovieService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
public class MovieController {
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/")
    public String showMovies(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        return "movies";
    }

    // Spring передаёт вошедшего пользователя в Principal.
    @PostMapping("/buy/{id}")
    public String buyMovie(@PathVariable int id, Principal user) {
        movieService.buyMovie(user.getName(), id);
        return "redirect:/library";
    }

    @GetMapping("/library")
    public String myMovies(Model model, Principal user) {
        model.addAttribute("movies", movieService.getMyMovies(user.getName()));
        return "library";
    }

    @GetMapping(value = "/video/{id}", produces = "video/mp4")
    @ResponseBody
    public ClassPathResource video(@PathVariable int id, Principal user) {
        int clip = movieService.getClip(user.getName(), id);
        return new ClassPathResource("films/" + clip + ".mp4");
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        return "admin";
    }

    @GetMapping("/admin/new")
    public String showAddForm(Model model) {
        model.addAttribute("movie", new Movie());
        return "form";
    }

    @GetMapping("/admin/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        model.addAttribute("movie", movieService.getMovieById(id));
        return "form";
    }

    @PostMapping("/admin/save")
    public String saveMovie(@ModelAttribute Movie movie, Model model) {
        try {
            movieService.saveMovie(movie);
            return "redirect:/admin";
        } catch (MovieException e) {
            model.addAttribute("message", e.getMessage());
            return "form";
        }
    }

    @PostMapping("/admin/delete/{id}")
    public String deleteMovie(@PathVariable int id) {
        movieService.deleteMovie(id);
        return "redirect:/admin";
    }

    @ExceptionHandler(MovieException.class)
    public String showError(MovieException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "message";
    }
}
