package flashcard.model;

/**
 * Base class of the exceptions this application reports on purpose
 * ValidationException and RepositoryException. Their messages are
 * written for the user, so a controller can catch @code AppException once and
 * show the message, whatever the exact subclass is (polymorphism).
 */
public class AppException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected AppException(String message) {
        super(message);
    }

    protected AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
