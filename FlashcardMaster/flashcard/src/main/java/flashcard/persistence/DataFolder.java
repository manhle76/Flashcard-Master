package flashcard.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Decides which folder holds the app's data files. A folder is not always
 * writable (Windows security settings, antivirus, OneDrive, ...), so more than
 * one place is tried.
 */
public final class DataFolder {
    /** The file that marks a folder as "already in use". */
    public static final String USERS_FILE = "users.json";

    private DataFolder() {
    }

    /** The normal choice: the user's home folder first, then a "data" folder where the program was started. */
    public static Path choose() {
        return choose(List.of(
                Path.of(System.getProperty("user.home"), ".flashcard-app"), // the same for every start location
                Path.of("data").toAbsolutePath()),                          // next to the project
                USERS_FILE);
    }

    /**
     * @param folders      the candidates, best first
     * @param existingFile name of the file that shows a folder already holds saved data
     */
    static Path choose(List<Path> folders, String existingFile) {
        // 1. keep using a folder that already holds data, so saved accounts are never "lost"
        for (Path folder : folders) {
            if (Files.exists(folder.resolve(existingFile))) {
                return folder;
            }
        }
        // 2. otherwise use the first folder that can really be created and written to
        for (Path folder : folders) {
            try {
                Files.createDirectories(folder);
                if (Files.isWritable(folder)) {
                    return folder;
                }
            } catch (IOException | RuntimeException e) {
                // not usable here, try the next folder
            }
        }
        return folders.get(0); // nothing works: saving will report a clear error
    }
}
