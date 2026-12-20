package cinema.service;

public class CinemaException extends RuntimeException {
    public enum Reason { INVALID, MISSING, CONFLICT, FORBIDDEN }
    private final Reason reason;

    public CinemaException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
