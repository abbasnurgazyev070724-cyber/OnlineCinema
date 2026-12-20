package cinema.web;

import cinema.service.CinemaException;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErrorHandler {
    @ExceptionHandler(CinemaException.class)
    public ResponseEntity<Map<String, String>> handle(CinemaException e) {
        int status = switch (e.reason()) {
            case INVALID -> 400;
            case MISSING -> 404;
            case CONFLICT -> 409;
            case FORBIDDEN -> 403;
        };
        return ResponseEntity.status(status).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> malformed() {
        return ResponseEntity.badRequest().body(Map.of("message", "Проверьте формат данных"));
    }
}
