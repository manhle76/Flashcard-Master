package flashcard.controller;

import flashcard.model.Card;
import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import flashcard.model.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/** The "Edit card" dialog: save, cancel or delete one card. */
public class EditCardController extends FormController {
    @FXML
    private Label deckNameLabel;
    @FXML
    private TextArea frontArea, backArea;

    private final FlashCardApp app;
    private final Navigator navigator;
    private final Deck deck;
    private final Card card;

    public EditCardController(FlashCardApp app, Navigator navigator, Deck deck, Card card) {
        this.app = app;
        this.navigator = navigator;
        this.deck = deck;
        this.card = card;
    }

    @FXML
    private void initialize() {
        deckNameLabel.setText(deck.getName());
        frontArea.setText(card.getQuestion());
        backArea.setText(card.getAnswer());
        hideErrorWhenEdited(frontArea, backArea);
    }

    @FXML
    private void onSave() {
        try {
            app.editCard(card, frontArea.getText(), backArea.getText());
        } catch (ValidationException e) {
            showError(e.getMessage());
            return;
        }
        closeWindow();
    }

    @FXML
    private void onCancel() {
        closeWindow(); // nothing changed, nothing saved
    }

    @FXML
    private void onDelete() {
        if (navigator.confirm("Delete this card? This cannot be undone.")) {
            app.deleteCard(deck, card);
            closeWindow();
        }
    }
}
