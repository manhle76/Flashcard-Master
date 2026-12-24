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

import flashcard.model.Card;
import flashcard.model.Deck;
import flashcard.model.RepositoryException;

class JsonDeckRepositoryTest {

    @TempDir
    Path folder;

    @Test
    void aMissingFileMeansNoDecksYet() {
        JsonDeckRepository repository = new JsonDeckRepository(folder.resolve("Decks.json"));

        assertTrue(repository.load().isEmpty());
    }

    @Test
    void savedDecksComeBackExactlyAsSaved() {
        JsonDeckRepository repository = new JsonDeckRepository(folder.resolve("data").resolve("Decks.json"));
        Deck java = new Deck("Java", "basics", List.of(
                new Card("What is OOP?", "Line one.\n\nLine two with \"quotes\"."),
                new Card("1", "1"),
                new Card("1", "1")));
        Deck math = new Deck("Math", "", List.of());

        repository.save(List.of(java, math));
        List<Deck> loaded = repository.load();

        assertEquals(2, loaded.size());
        assertEquals("Java", loaded.get(0).getName());
        assertEquals("basics", loaded.get(0).getDescription());
        assertEquals(3, loaded.get(0).size());
        assertEquals("Line one.\n\nLine two with \"quotes\".", loaded.get(0).getCards().get(0).getAnswer());
        assertEquals("Math", loaded.get(1).getName());
        assertTrue(loaded.get(1).isEmpty());
    }

    @Test
    void savingTwiceReplacesTheFileAndLeavesNoTemporaryFile() throws IOException {
        Path file = folder.resolve("Decks.json");
        JsonDeckRepository repository = new JsonDeckRepository(file);

        repository.save(List.of(new Deck("One", "")));
        repository.save(List.of(new Deck("Two", "")));

        assertEquals(1, repository.load().size());
        assertEquals("Two", repository.load().get(0).getName());
        assertFalse(Files.exists(folder.resolve("Decks.json.tmp")));
    }

    @Test
    void readsTheFileFormatThatEarlierVersionsWrote() throws IOException {
        Path file = folder.resolve("Decks.json");
        Files.writeString(file, "{\n  \"Java\" : {\n    \"name\" : \"Java\",\n    \"description\" : \"\",\n"
                + "    \"cards\" : [ {\n      \"question\" : \"21 - 7\",\n      \"answer\" : \"14\"\n    } ]\n  }\n}",
                StandardCharsets.UTF_8);

        List<Deck> decks = new JsonDeckRepository(file).load();

        assertEquals(1, decks.size());
        assertEquals("21 - 7", decks.get(0).getCards().get(0).getQuestion());
    }

    @Test
    void aDamagedFileIsReportedAndLeftUntouched() throws IOException {
        Path file = folder.resolve("Decks.json");
        String damaged = "{ this is not json";
        Files.writeString(file, damaged, StandardCharsets.UTF_8);
        JsonDeckRepository repository = new JsonDeckRepository(file);

        assertThrows(RepositoryException.class, repository::load);

        assertEquals(damaged, Files.readString(file, StandardCharsets.UTF_8));
    }
}
