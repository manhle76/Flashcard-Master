package flashcard.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class DataFolderTest {

    @Test
    void keepsUsingAFolderThatAlreadyHoldsSavedData() throws IOException {
        Path root = Files.createTempDirectory("folders");
        Path first = root.resolve("first");
        Path second = root.resolve("second");
        Files.createDirectories(second);
        Files.writeString(second.resolve("users.json"), "{}");

        Path chosen = DataFolder.choose(List.of(first, second), "users.json");

        assertEquals(second, chosen);
    }

    @Test
    void usesTheFirstFolderThatCanReallyBeCreated() throws IOException {
        Path root = Files.createTempDirectory("folders");
        Path blocked = root.resolve("blocked");
        Files.writeString(blocked, "I am a file, so a folder cannot be created here");
        Path usable = root.resolve("usable");

        Path chosen = DataFolder.choose(List.of(blocked, usable), "users.json");

        assertEquals(usable, chosen);
        assertTrue(Files.isDirectory(usable));
    }

    @Test
    void ifNothingWorksTheFirstFolderIsReturnedSoSavingCanReportAClearError() throws IOException {
        Path root = Files.createTempDirectory("folders");
        Path blockedOne = root.resolve("one");
        Path blockedTwo = root.resolve("two");
        Files.writeString(blockedOne, "file");
        Files.writeString(blockedTwo, "file");

        assertEquals(blockedOne, DataFolder.choose(List.of(blockedOne, blockedTwo), "users.json"));
    }
}
