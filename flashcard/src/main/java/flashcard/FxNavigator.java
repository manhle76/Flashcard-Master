package flashcard;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.Deque;

import flashcard.controller.AddCardController;
import flashcard.controller.AboutController;
import flashcard.controller.CardListController;
import flashcard.controller.CreateDeckController;
import flashcard.controller.DeckListController;
import flashcard.controller.EditDeckController;
import flashcard.controller.Disposable;
import flashcard.controller.EditCardController;
import flashcard.controller.Navigator;
import flashcard.controller.StudyController;
import flashcard.model.Card;
import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * The JavaFX implementation of Navigator.
 *
 *
 * Factory: it builds each controller with its dependencies and hands
 * it to the FXMLLoader, thus, controllers get everything through their
 * constructor instead of "setModel(...)" calls.
 *
 */
public final class FxNavigator implements Navigator {
    private static final String DECK_LIST_VIEW = "/view/DeckListView.fxml";
    private static final String ABOUT_VIEW = "/view/AboutView.fxml";
    private static final String CARD_LIST_VIEW = "/view/CardListView.fxml";
    private static final String CREATE_DECK_VIEW = "/view/CreateDeckView.fxml";
    private static final String EDIT_DECK_VIEW = "/view/EditDeckView.fxml";
    private static final String ADD_CARD_VIEW = "/view/AddCardView.fxml";
    private static final String EDIT_CARD_VIEW = "/view/EditCardView.fxml";
    private static final String STUDY_VIEW = "/view/StudyView.fxml";

    private final FlashCardApp app;
    private final Runnable onLogout;

    /**
     * The open windows, the top one first. Every window except the main one is
     * application-modal, so the newest window is always the one the user is
     * working in. It becomes the owner of the next dialog or alert.
     *
     * User can only interact with current window
     */
    private final Deque<Window> openWindows = new ArrayDeque<>();

    /**
     * @param app      the model of the logged-in user
     * @param onLogout what to do when the user logs out (the composition root decides)
     */
    public FxNavigator(FlashCardApp app, Runnable onLogout) {
        this.app = app;
        this.onLogout = onLogout;
    }

    /** Shows the main window (the deck list). */
    public void showMainWindow(Stage stage) {
        Parent root = load(DECK_LIST_VIEW, new DeckListController(app, this));
        stage.setTitle("Flashcard Application");
        stage.setScene(new Scene(root));
        stage.sizeToScene();
        stage.centerOnScreen();
        openWindows.push(stage);
        stage.show();
    }

    @Override
    public void showCreateDeck() {
        showModal("Create Deck", CREATE_DECK_VIEW, new CreateDeckController(app));
    }

    @Override
    public void showAbout() {
        showModal("About Flashcard Master", ABOUT_VIEW, new AboutController());
    }

    @Override
    public void showEditDeck(Deck deck) {
        showModal("Edit Deck", EDIT_DECK_VIEW, new EditDeckController(app, deck));
    }

    @Override
    public void showCardList(Deck deck) {
        showModal(deck.getName(), CARD_LIST_VIEW, new CardListController(app, this, deck));
    }

    @Override
    public void showAddCard(Deck deck) {
        showModal("Add Card", ADD_CARD_VIEW, new AddCardController(app, deck));
    }

    @Override
    public void showEditCard(Deck deck, Card card) {
        showModal("Edit Card", EDIT_CARD_VIEW, new EditCardController(app, this, deck, card));
    }

    @Override
    public void showStudy(Deck deck) {
        showModal("Study " + deck.getName(), STUDY_VIEW, new StudyController(this, deck));
    }

    @Override
    public boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(openWindows.peek());
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    @Override
    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.initOwner(openWindows.peek());
        alert.showAndWait();
    }

    @Override
    public void logout() {
        onLogout.run();
    }

    // ------------------------------------------------------------------ helpers

    /** Loads an FXML file and uses the given, already built controller for it. */
    private Parent load(String resource, Object controller) {
        FXMLLoader loader = new FXMLLoader(FxNavigator.class.getResource(resource));
        loader.setControllerFactory(type -> controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + resource, e);
        }
    }

    /** Opens a window that blocks the others until it is closed. */
    private void showModal(String title, String resource, Object controller) {
        Parent root = load(resource, controller);

        Stage stage = new Stage();
        stage.initOwner(openWindows.peek());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setOnHidden(e -> {
            openWindows.remove(stage);
            if (controller instanceof Disposable disposable) {
                disposable.dispose();
            }
        });

        openWindows.push(stage);
        stage.showAndWait();
    }
}
