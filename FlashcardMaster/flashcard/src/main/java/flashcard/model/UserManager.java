package flashcard.model;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Sign up, log in and log out.
 *
 * Rules (all checked here, so every screen behaves the same):
 *
 * usernames have 3-20 characters (letters, digits, '.', '_', '-') and are not case sensitive;
 * passwords have at least 4 characters and are stored only as a salted hash;
 * a failed login never says whether the username or the password was wrong.
 *
 */
public class UserManager {
    public static final int MIN_PASSWORD_LENGTH = 4;

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_.-]{2,19}");
    private static final String BAD_LOGIN = "Invalid username or password.";

    private final UserRepository repository;
    private final PasswordHasher hasher;
    private final Map<String, User> users = new LinkedHashMap<>();
    private User currentUser; // null while nobody is logged in

    /** @throws RepositoryException if the saved accounts cannot be read */
    public UserManager(UserRepository repository, PasswordHasher hasher) {
        this.repository = Objects.requireNonNull(repository);
        this.hasher = Objects.requireNonNull(hasher);
        for (User user : repository.load()) {
            users.put(user.getUsername(), user);
        }
    }

    /**
     * Creates and saves a new account. It does not log the person in.
     *
     * @throws ValidationException if the username or password is not allowed, or the name is taken
     * @throws RepositoryException if the account cannot be saved
     */
    public User register(String username, String password) {
        String name = normalize(username);
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("The password must have at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (users.containsKey(name)) {
            throw new ValidationException("Username already exists.");
        }

        User user = new User(name, hasher.hash(password));
        users.put(name, user);
        try {
            repository.save(users.values());
        } catch (RepositoryException e) {
            users.remove(name); // not saved, so it must not exist in memory either
            throw e;
        }
        return user;
    }

    /**
     * Checks the credentials and makes the user the current user.
     *
     * @throws ValidationException if the username or password is wrong
     */
    public User login(String username, String password) {
        String name = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        User user = users.get(name);
        if (user == null || !user.checkPassword(password, hasher)) {
            throw new ValidationException(BAD_LOGIN);
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    private static String normalize(String username) {
        String name = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (!USERNAME.matcher(name).matches()) {
            throw new ValidationException(
                    "The username must have 3-20 characters: letters, digits, '.', '_' or '-'.");
        }
        return name;
    }
}
