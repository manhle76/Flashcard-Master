package flashcard.model;

import java.util.Objects;

/**
 * An account: a username and the stored form of its password.
 *
 * Encapsulation: the raw password is never kept. Callers ask the user to
 * check a typed password and cannot read it back. A user's decks are stored 
 * separately in UserManager, so this class only has to describe who the person is.
 */
public class User {
    private final String username;
    private final String passwordHash;

    public User(String username, String passwordHash) {
        this.username = Objects.requireNonNull(username);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public String getUsername() {
        return username;
    }

    /** The stored form of the password. Only the repository needs this, to save the account. */
    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean checkPassword(String typedPassword, PasswordHasher hasher) {
        return hasher.matches(typedPassword, passwordHash);
    }
}
