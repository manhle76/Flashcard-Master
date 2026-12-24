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
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import flashcard.model.Card;
import flashcard.model.Deck;
import flashcard.model.DeckRepository;
import flashcard.model.RepositoryException;

/**
 * Stores one user's decks in one JSON file. The file looks like this:
 *
 *
 * { "Java" : { "name" : "Java", "description" : "", "cards" : [ { "question" : "...", "answer" : "..." } ] } }
 *
 *
 * The JSON is read and written by hand (as a tree) instead of letting Jackson
 * fill the model classes. That keeps Jackson out of the model, so Card and Deck
 * stay plain Java classes that validate themselves. The safety rules (damaged
 * file, crash during save) are in AtomicJsonFile.
 */
public class JsonDeckRepository implements DeckRepository {
    private final AtomicJsonFile jsonFile;

    public JsonDeckRepository(Path file) {
        this.jsonFile = new AtomicJsonFile(file);
    }

    @Override
    public List<Deck> load() {
        List<Deck> decks = new ArrayList<>();
        try {
            Optional<JsonNode> root = jsonFile.read();
            if (root.isEmpty()) {
                return decks; // first run: nothing saved yet
            }
            if (!root.get().isObject()) {
                throw new IOException("the file does not contain a list of decks");
            }
            Iterator<Map.Entry<String, JsonNode>> entries = root.get().fields();
            while (entries.hasNext()) {
                Map.Entry<String, JsonNode> entry = entries.next();
                decks.add(readDeck(entry.getKey(), entry.getValue()));
            }
            return decks;
        } catch (IOException | RuntimeException e) {
            throw new RepositoryException(
                    "Could not read your decks from " + jsonFile.path() + " (" + e.getMessage() + ").", e);
        }
    }

    @Override
    public void save(Collection<Deck> decks) {
        ObjectNode root = jsonFile.newObject();
        for (Deck deck : decks) {
            ObjectNode deckNode = root.putObject(deck.getName());
            deckNode.put("name", deck.getName());
            deckNode.put("description", deck.getDescription());
            ArrayNode cardNodes = deckNode.putArray("cards");
            for (Card card : deck.getCards()) {
                ObjectNode cardNode = cardNodes.addObject();
                cardNode.put("question", card.getQuestion());
                cardNode.put("answer", card.getAnswer());
            }
        }
        try {
            jsonFile.write(root);
        } catch (IOException e) {
            throw new RepositoryException(
                    "Could not save your decks to " + jsonFile.path() + " (" + e.getMessage() + ").", e);
        }
    }

    private static Deck readDeck(String key, JsonNode node) {
        String name = node.path("name").asText(key);
        String description = node.path("description").asText("");
        List<Card> cards = new ArrayList<>();
        for (JsonNode cardNode : node.path("cards")) {
            cards.add(new Card(cardNode.path("question").asText(""), cardNode.path("answer").asText("")));
        }
        return new Deck(name, description, cards);
    }
}
