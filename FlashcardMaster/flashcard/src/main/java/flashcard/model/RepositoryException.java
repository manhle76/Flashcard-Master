package flashcard.model;

/** Data could not be read or written (disk problem, damaged file, ...). */
public class RepositoryException extends AppException {
    private static final long serialVersionUID = 1L;

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
