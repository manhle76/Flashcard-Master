package flashcard.controller;

import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import flashcard.model.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/** The "Edit deck" dialog: change the name and the description of a deck. */
public class EditDeckController extends FormController {
    @FXML
    private TextField nameField;
    @FXML
    private TextArea descriptionArea;

    private final FlashCardApp app;
    private final Deck deck;

    public EditDeckController(FlashCardApp app, Deck deck) {
        this.app = app;
        this.deck = deck;
    }

    @FXML
    private void initialize() {
        nameField.setText(deck.getName());
        descriptionArea.setText(deck.getDescription());
        descriptionArea.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().length() <= Deck.MAX_DESCRIPTION_LENGTH ? change : null));
        hideErrorWhenEdited(nameField);
    }

    @FXML
    private void onSave() {
        try {
            app.editDeck(deck, nameField.getText(), descriptionArea.getText());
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
}
