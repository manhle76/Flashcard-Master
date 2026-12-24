package flashcard.persistence;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import flashcard.model.User;
import flashcard.model.UserRepository;

/** Keeps the accounts in memory only. Used by tests (and shows the interface can be swapped). */
public class InMemoryUserRepository implements UserRepository {
    private List<User> stored = new ArrayList<>();
    private int saveCount;

    @Override
    public List<User> load() {
        return new ArrayList<>(stored);
    }

    @Override
    public void save(Collection<User> users) {
        stored = new ArrayList<>(users);
        saveCount++;
    }

    public int getSaveCount() {
        return saveCount;
    }
}
