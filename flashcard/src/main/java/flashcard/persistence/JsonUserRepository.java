package flashcard.persistence;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import flashcard.model.RepositoryException;
import flashcard.model.User;
import flashcard.model.UserRepository;

/**
 * Stores the accounts in one JSON file. Only the salted password hash is saved,
 * never the password:
 *
 *
 * { "alice" : { "username" : "alice", "passwordHash" : "65536$salt$hash" } }
 *
 */
public class JsonUserRepository implements UserRepository {
    private final AtomicJsonFile jsonFile;

    public JsonUserRepository(Path file) {
        this.jsonFile = new AtomicJsonFile(file);
    }

    @Override
    public List<User> load() {
        List<User> users = new ArrayList<>();
        try {
            Optional<JsonNode> root = jsonFile.read();
            if (root.isEmpty()) {
                return users; // first run: nobody has signed up yet
            }
            if (!root.get().isObject()) {
                throw new IOException("the file does not contain a list of accounts");
            }
            Iterator<Map.Entry<String, JsonNode>> entries = root.get().fields();
            while (entries.hasNext()) {
                Map.Entry<String, JsonNode> entry = entries.next();
                JsonNode node = entry.getValue();
                users.add(new User(node.path("username").asText(entry.getKey()), node.path("passwordHash").asText("")));
            }
            return users;
        } catch (IOException | RuntimeException e) {
            throw new RepositoryException(
                    "Could not read the accounts from " + jsonFile.path() + " (" + e.getMessage() + ").", e);
        }
    }

    @Override
    public void save(Collection<User> users) {
        ObjectNode root = jsonFile.newObject();
        for (User user : users) {
            ObjectNode userNode = root.putObject(user.getUsername());
            userNode.put("username", user.getUsername());
            userNode.put("passwordHash", user.getPasswordHash());
        }
        try {
            jsonFile.write(root);
        } catch (IOException e) {
            throw new RepositoryException(
                    "Could not save the accounts to " + jsonFile.path() + " (" + e.getMessage() + ").", e);
        }
    }
}
