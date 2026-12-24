package flashcard.persistence;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Reads and writes one JSON file safely. Both repositories use it, so the
 * safety rules exist once:
 *
 * a file that is missing or empty is "no data yet", but a file that cannot
 * be read is an error. It is never treated as empty, because the next save
 * would then overwrite the user's data;
 * a save writes a temporary file first and then renames it, so a crash in
 * the middle of a save cannot leave a half-written file.
 *
 */
final class AtomicJsonFile {
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper();

    AtomicJsonFile(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath();
    }

    Path path() {
        return file;
    }

    ObjectNode newObject() {
        return mapper.createObjectNode();
    }

    /**
     * @return the JSON in the file, or empty if there is no file or it is empty
     * @throws IOException if the file exists but cannot be read or is not valid JSON
     */
    Optional<JsonNode> read() throws IOException {
        if (Files.notExists(file)) {
            return Optional.empty();
        }
        JsonNode root = mapper.readTree(file.toFile());
        if (root == null || root.isMissingNode()) {
            return Optional.empty();
        }
        return Optional.of(root);
    }

    /** Writes the JSON (pretty printed), creating the folder if needed. */
    void write(JsonNode root) throws IOException {
        Path folder = file.getParent();
        if (!Files.isDirectory(folder)) {
            Files.createDirectories(folder);
        }
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        mapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), root);
        try {
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
