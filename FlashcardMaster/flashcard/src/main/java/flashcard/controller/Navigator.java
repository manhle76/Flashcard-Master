package flashcard.controller;

import flashcard.model.Card;
import flashcard.model.Deck;

/**
 * Everything a controller may ask the application to show. Controllers
 * use this interface and never create windows or load FXML themselves, so the
 * "open a window" code exists once (DRY) and controllers can be tested with a
 * fake Navigator (Dependency Inversion).
 *
 * Pattern: Mediator / Facade for navigation. The JavaFX implementation is
 * {@code flashcard.FxNavigator}.
 */
public interface Navigator {

    void showCreateDeck();

    void showAbout();

    void showEditDeck(Deck deck);

    void showCardList(Deck deck);

    void showAddCard(Deck deck);

    void showEditCard(Deck deck, Card card);

    void showStudy(Deck deck);

    /** Asks an OK/Cancel question; returns true only if the user chose OK. */
    boolean confirm(String message);

    void showError(String message);

    /** Ends the session and shows the login screen again. */
    void logout();
}
