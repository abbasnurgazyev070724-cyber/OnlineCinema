package cinema.domain;

import java.time.LocalDateTime;

public record Purchase(String viewer, long movieId, int paid, LocalDateTime boughtAt) {}
