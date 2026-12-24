package flashcard.model;

import java.util.Collection;
import java.util.List;

/**
 * REPOSITORY pattern: the model depends on this
 * interface, and the storage details (JSON file today, a database later) live in
 * classes that implement it. The interface belongs to the model package so the
 * dependency points from storage to model, never the other way round.
 */
public interface DeckRepository {

    /** @throws RepositoryException if the stored decks cannot be read */
    List<Deck> load();

    /** @throws RepositoryException if the decks cannot be written */
    void save(Collection<Deck> decks);
}
