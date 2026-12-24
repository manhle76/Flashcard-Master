package flashcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import flashcard.persistence.InMemoryUserRepository;

class UserManagerTest {
    private InMemoryUserRepository repository;
    private PasswordHasher hasher;
    private UserManager users;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        hasher = new PasswordHasher(4); // fast for tests
        users = new UserManager(repository, hasher);
    }

    @Test
    void anAccountCanBeCreatedAndThenUsedToLogIn() {
        users.register("alice", "secret");

        User user = users.login("alice", "secret");

        assertEquals("alice", user.getUsername());
        assertTrue(users.getCurrentUser().isPresent());
    }

    @Test
    void registeringDoesNotLogThePersonIn() {
        users.register("alice", "secret");

        assertFalse(users.getCurrentUser().isPresent());
    }

    @Test
    void usernamesAreNotCaseSensitiveAndCannotBeUsedTwice() {
        users.register("Alice", "secret");

        assertEquals("alice", users.login("ALICE", "secret").getUsername());
        ValidationException e = assertThrows(ValidationException.class, () -> users.register("alice", "other"));
        assertEquals("Username already exists.", e.getMessage());
    }

    @Test
    void rejectsUsernamesThatAreUnsafeOrTheWrongLength() {
        List<String> bad = java.util.Arrays.asList(null, "", "ab", "a b c", "x".repeat(21), "../evil", "a/b", "-abc");
        for (String name : bad) {
            assertThrows(ValidationException.class, () -> users.register(name, "secret"));
        }
        assertEquals(0, repository.getSaveCount());
    }

    @Test
    void rejectsPasswordsThatAreTooShort() {
        assertThrows(ValidationException.class, () -> users.register("alice", "abc"));
        assertThrows(ValidationException.class, () -> users.register("alice", null));

        users.register("alice", "abcd"); // exactly the minimum is fine
    }

    @Test
    void aWrongPasswordAndAnUnknownUserGetTheSameMessage() {
        users.register("alice", "secret");

        ValidationException wrongPassword = assertThrows(ValidationException.class, () -> users.login("alice", "nope"));
        ValidationException unknownUser = assertThrows(ValidationException.class, () -> users.login("bob", "secret"));

        assertEquals("Invalid username or password.", wrongPassword.getMessage());
        assertEquals(wrongPassword.getMessage(), unknownUser.getMessage());
        assertFalse(users.getCurrentUser().isPresent());
    }

    @Test
    void loggingOutForgetsTheCurrentUser() {
        users.register("alice", "secret");
        users.login("alice", "secret");

        users.logout();

        assertFalse(users.getCurrentUser().isPresent());
    }

    @Test
    void thePasswordIsNeverKeptInPlainText() {
        User user = users.register("alice", "secret");

        assertFalse(user.getPasswordHash().contains("secret"));
        assertTrue(user.checkPassword("secret", hasher));
        assertFalse(user.checkPassword("wrong", hasher));
    }

    @Test
    void registeringSavesTheAccountOnce() {
        users.register("alice", "secret");

        assertEquals(1, repository.getSaveCount());
    }

    @Test
    void accountsAreStillThereAfterARestart() {
        users.register("alice", "secret");

        UserManager restarted = new UserManager(repository, hasher);

        assertEquals("alice", restarted.login("alice", "secret").getUsername());
    }

    @Test
    void anAccountThatCouldNotBeSavedDoesNotExist() {
        UserRepository failing = new UserRepository() {
            @Override
            public List<User> load() {
                return List.of();
            }

            @Override
            public void save(Collection<User> toSave) {
                throw new RepositoryException("disk full", null);
            }
        };
        UserManager brokenUsers = new UserManager(failing, hasher);

        assertThrows(RepositoryException.class, () -> brokenUsers.register("alice", "secret"));

        assertThrows(ValidationException.class, () -> brokenUsers.login("alice", "secret"));
    }

    @Test
    void aDamagedAccountFileStopsTheStartInsteadOfStartingEmpty() {
        UserRepository damaged = new UserRepository() {
            @Override
            public List<User> load() {
                throw new RepositoryException("file is damaged", null);
            }

            @Override
            public void save(Collection<User> toSave) {
                throw new AssertionError("must never save after a failed load");
            }
        };

        assertThrows(RepositoryException.class, () -> new UserManager(damaged, hasher));
    }

    @Test
    void bothKindsOfApplicationErrorCanBeCaughtAsOne() {
        // the login screen catches AppException once and shows the message
        assertTrue(new ValidationException("x") instanceof AppException);
        assertTrue(new RepositoryException("x", null) instanceof AppException);
    }
}
