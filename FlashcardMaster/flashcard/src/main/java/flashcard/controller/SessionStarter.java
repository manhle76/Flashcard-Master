package flashcard.controller;

import flashcard.model.User;

/**
 * What the login screen needs from the rest of the program: "start the app for
 * this user". The login controller does not know how that is done (which
 * repository, which window), so it depends on this small interface only. => Loose coupling
 */
@FunctionalInterface
public interface SessionStarter {

    /** @throws flashcard.model.AppException if this user's data cannot be opened */
    void start(User user);
}
