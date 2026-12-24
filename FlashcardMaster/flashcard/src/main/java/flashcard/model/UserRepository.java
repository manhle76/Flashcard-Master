package flashcard.model;

import java.util.Collection;
import java.util.List;

/**
 * REPOSITORY pattern for accounts (the same idea as DeckRepository with
 * UserManager) does not know whether accounts live in a file or a database.
 */
public interface UserRepository {

    /** @throws RepositoryException if the stored accounts cannot be read */
    List<User> load();

    /** @throws RepositoryException if the accounts cannot be written */
    void save(Collection<User> users);
}
