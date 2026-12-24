package flashcard.model;

/**
 * Thrown when user input breaks a domain rule (blank question, duplicate deck
 * name, bad password, ...). The message is written for the user, so a controller
 * can show it as-is.
 */
public class ValidationException extends AppException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
