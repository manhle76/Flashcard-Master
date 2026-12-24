package flashcard.controller;

import flashcard.view.Ui;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;

/**
 * INHERITANCE: the common part of the four form dialogs (create deck, edit
 * deck, add card, edit card). Each of them has a red message label under its
 * form, hides that message when the user types again, and closes its own window.
 * That behaviour is written once here, and each dialog adds only what is
 * different (which fields it has and what "save" means).
 *
 * FXMLLoader also fills the {@code errorLabel} field of this superclass,
 * because every form FXML file has {@code fx:id="errorLabel"}.
 */
public abstract class FormController {
    @FXML
    protected Label errorLabel;

    /** Shows a (red) message under the form, for example a validation error. */
    protected void showError(String message) {
        Ui.showMessage(errorLabel, message);
    }

    protected void hideError() {
        Ui.hideMessage(errorLabel);
    }

    /** Hides the message as soon as the user edits one of the given fields. */
    protected void hideErrorWhenEdited(TextInputControl... fields) {
        for (TextInputControl field : fields) {
            field.textProperty().addListener((obs, oldText, newText) -> hideError());
        }
    }

    /** Closes the window this form is in. */
    protected void closeWindow() {
        Ui.closeWindowOf(errorLabel);
    }
}
