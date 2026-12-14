package exceptions;

// Thrown when a schedule cannot be created or changed.
public class SchedulingException extends Exception {

    private static final long serialVersionUID = 1L;

    public SchedulingException(String message) {
        super(message);
    }

    // Keeps the original exception as the "cause".
    public SchedulingException(String message, Throwable cause) {
        super(message, cause);
    }
}
