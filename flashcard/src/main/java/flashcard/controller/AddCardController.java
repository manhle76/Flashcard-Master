package flashcard.controller;

import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import flashcard.model.ValidationException;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

/** The "Add card" dialog. It stays open so several cards can be added in a row. */
public class AddCardController extends FormController {
    @FXML
    private Label deckNameLabel;
    @FXML
    private TextArea frontArea, backArea;

    private final FlashCardApp app;
    private final Deck deck;

    public AddCardController(FlashCardApp app, Deck deck) {
        this.app = app;
        this.deck = deck;
    }

    @FXML
    private void initialize() {
        deckNameLabel.setText(deck.getName());
        hideErrorWhenEdited(frontArea, backArea);
    }

    @FXML
    private void onAdd() {
        try {
            app.addCard(deck, frontArea.getText(), backArea.getText());
        } catch (ValidationException e) {
            showError(e.getMessage());
            return;
        }

        showSuccessMessage();

        // ready for the next card
        frontArea.clear();
        backArea.clear();
        frontArea.requestFocus();
    }

    @FXML
    private void onClose() {
        closeWindow();
    }

    /** A small green "Card added" note at the bottom of the window that disappears after half a second. */
    private void showSuccessMessage() {
        Label message = new Label("Card added successfully!");
        message.getStyleClass().add("success-popup");

        StackPane container = new StackPane(message);
        container.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        Popup popup = new Popup();
        popup.getContent().add(container);
        popup.setAutoFix(true);
        popup.setAutoHide(true);

        Window window = errorLabel.getScene().getWindow();
        popup.show(window, window.getX() + 15, window.getY() + window.getHeight() - 70);

        PauseTransition delay = new PauseTransition(Duration.millis(500));
        delay.setOnFinished(event -> popup.hide());
        delay.play();
    }
}
