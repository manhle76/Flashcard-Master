package flashcard.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import flashcard.model.PasswordHasher;
import flashcard.model.RepositoryException;
import flashcard.model.User;

class JsonUserRepositoryTest {

    @TempDir
    Path folder;

    @Test
    void aMissingFileMeansNobodyHasSignedUpYet() {
        JsonUserRepository repository = new JsonUserRepository(folder.resolve("users.json"));

        assertTrue(repository.load().isEmpty());
    }

    @Test
    void savedAccountsComeBackAndKeepTheirOrder() {
        PasswordHasher hasher = new PasswordHasher(4);
        JsonUserRepository repository = new JsonUserRepository(folder.resolve("data").resolve("users.json"));

        repository.save(List.of(new User("zoe", hasher.hash("pass-zoe")), new User("adam", hasher.hash("pass-adam"))));
        List<User> loaded = repository.load();

        assertEquals(2, loaded.size());
        assertEquals("zoe", loaded.get(0).getUsername());
        assertTrue(loaded.get(0).checkPassword("pass-zoe", hasher));
        assertFalse(loaded.get(0).checkPassword("pass-adam", hasher));
        assertEquals("adam", loaded.get(1).getUsername());
    }

    @Test
    void theFileNeverContainsThePassword() throws IOException {
        Path file = folder.resolve("users.json");
        PasswordHasher hasher = new PasswordHasher(4);

        new JsonUserRepository(file).save(List.of(new User("alice", hasher.hash("my-secret-password"))));

        assertFalse(Files.readString(file, StandardCharsets.UTF_8).contains("my-secret-password"));
        assertFalse(Files.exists(folder.resolve("users.json.tmp")));
    }

    @Test
    void aDamagedFileIsReportedAndLeftUntouched() throws IOException {
        Path file = folder.resolve("users.json");
        String damaged = "{ this is not json";
        Files.writeString(file, damaged, StandardCharsets.UTF_8);
        JsonUserRepository repository = new JsonUserRepository(file);

        assertThrows(RepositoryException.class, repository::load);

        assertEquals(damaged, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void aFileThatIsNotAListOfAccountsIsReported() throws IOException {
        Path file = folder.resolve("users.json");
        Files.writeString(file, "[1, 2, 3]", StandardCharsets.UTF_8);

        assertThrows(RepositoryException.class, () -> new JsonUserRepository(file).load());
    }
}
