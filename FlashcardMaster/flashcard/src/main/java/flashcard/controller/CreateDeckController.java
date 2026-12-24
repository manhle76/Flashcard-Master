package flashcard.controller;

import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import flashcard.model.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/** The "Create deck" dialog. The rules (empty/duplicate name, length) live in the model. */
public class CreateDeckController extends FormController {
    @FXML
    private TextField nameField;
    @FXML
    private TextArea descriptionArea;

    private final FlashCardApp app;

    public CreateDeckController(FlashCardApp app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        hideErrorWhenEdited(nameField);
        descriptionArea.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().length() <= Deck.MAX_DESCRIPTION_LENGTH ? change : null));
    }

    @FXML
    private void onCreate() {
        try {
            app.createDeck(nameField.getText(), descriptionArea.getText());
        } catch (ValidationException e) {
            showError(e.getMessage());
            return;
        }
        closeWindow();
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }
}
