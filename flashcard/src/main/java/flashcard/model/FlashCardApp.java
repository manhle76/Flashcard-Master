package flashcard.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * The single entry point to the model.
 *
 * Facade: controllers talk to this class, not to the repository or
 * to the deck's internals.
 * Observer (subject): every change is saved and then announced to
 * the registered ModelListeners.
 *
 * Because every change goes through here, no controller has to remember to
 * call "save" (before, forgetting it meant silent data loss).
 */
public class FlashCardApp {
    private final DeckRepository repository;
    private final Map<String, Deck> decks = new LinkedHashMap<>(); // keeps the order
    private final List<ModelListener> listeners = new ArrayList<>();

    /** @throws RepositoryException if the saved decks cannot be read */
    public FlashCardApp(DeckRepository repository) {
        this.repository = Objects.requireNonNull(repository);
        for (Deck deck : repository.load()) {
            decks.put(deck.getName(), deck);
        }
    }

    // ------------------------------------------------------------ queries

    /** A snapshot of all decks, in the order they were created. */
    public List<Deck> getDecks() {
        return List.copyOf(decks.values());
    }

    public Optional<Deck> findDeck(String name) {
        return Optional.ofNullable(decks.get(name));
    }

    // ------------------------------------------------------------ commands

    /** @throws ValidationException if the name is empty/used or the description is too long */
    public Deck createDeck(String name, String description) {
        Deck deck = new Deck(name, description);
        if (decks.containsKey(deck.getName())) {
            throw new ValidationException("A deck with this name already exists.");
        }
        decks.put(deck.getName(), deck);
        changed();
        return deck;
    }

    /**
     * Changes the name and description of a deck. The deck keeps its place in the list.
     *
     * @throws ValidationException if the name is empty or used by another deck,
     *                             or the description is too long
     */
    public void editDeck(Deck deck, String newName, String newDescription) {
        requireKnown(deck);
        String name = Deck.checkName(newName);
        String description = Deck.checkDescription(newDescription);
        if (!name.equals(deck.getName()) && decks.containsKey(name)) {
            throw new ValidationException("A deck with this name already exists.");
        }
        if (name.equals(deck.getName()) && description.equals(deck.getDescription())) {
            return; // nothing to save
        }

        deck.update(name, description);
        List<Deck> inOrder = new ArrayList<>(decks.values());
        decks.clear(); // the map is keyed by name, so rebuild it in the same order
        for (Deck each : inOrder) {
            decks.put(each.getName(), each);
        }
        changed();
    }

    public void deleteDeck(Deck deck) {
        requireKnown(deck);
        decks.remove(deck.getName());
        changed();
    }

    /** @throws ValidationException if the question or the answer is empty */
    public Card addCard(Deck deck, String question, String answer) {
        requireKnown(deck);
        Card card = new Card(question, answer);
        deck.addCard(card);
        changed();
        return card;
    }

    /** @throws ValidationException if the question or the answer is empty */
    public void editCard(Card card, String question, String answer) {
        card.edit(question, answer);
        changed();
    }

    public void deleteCard(Deck deck, Card card) {
        requireKnown(deck);
        if (deck.removeCard(card)) {
            changed();
        }
    }

    // ------------------------------------------------------------ observer

    public void addListener(ModelListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void removeListener(ModelListener listener) {
        listeners.remove(listener);
    }

    // ------------------------------------------------------------ internals

    private void requireKnown(Deck deck) {
        if (decks.get(deck.getName()) != deck) {
            throw new IllegalArgumentException("Unknown deck: " + deck.getName());
        }
    }

    /** Save, then tell the views. The views are told even if saving fails, so they match memory. */
    private void changed() {
        try {
            repository.save(getDecks());
        } finally {
            for (ModelListener listener : List.copyOf(listeners)) { // copy: a listener may unregister itself
                listener.modelChanged();
            }
        }
    }
}
