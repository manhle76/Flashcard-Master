package flashcard.model;

/** Small helper so every entity validates text the same way */
final class Texts {

    private Texts() {
    }

    /** @return the text without leading/trailing spaces; never blank. */
    static String requireText(String value, String messageIfBlank) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(messageIfBlank);
        }
        return value.trim();
    }
}
