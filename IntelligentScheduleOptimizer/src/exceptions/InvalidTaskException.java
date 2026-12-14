package exceptions;

// Thrown when task data entered by the user is not acceptable.
public class InvalidTaskException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidTaskException(String message) {
        super(message);
    }
}
