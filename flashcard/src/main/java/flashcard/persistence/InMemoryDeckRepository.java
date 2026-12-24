package flashcard.persistence;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import flashcard.model.Deck;
import flashcard.model.DeckRepository;

/**
 * Keeps the decks in memory only. It is a second implementation of
 * DeckRepository, which shows the interface really can be swapped
 * (Liskov Substitution), and it makes the model easy to test without files.
 */
public class InMemoryDeckRepository implements DeckRepository {
    private List<Deck> stored = new ArrayList<>();
    private int saveCount;

    @Override
    public List<Deck> load() {
        return new ArrayList<>(stored);
    }

    @Override
    public void save(Collection<Deck> decks) {
        stored = new ArrayList<>(decks);
        saveCount++;
    }

    /** How many times {@link #save} was called (handy in tests). */
    public int getSaveCount() {
        return saveCount;
    }
}
