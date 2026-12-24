package flashcard.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

/**
 * Controller for the About screen.
 */
public class AboutController {

    @FXML
    private Button closeButton;

    @FXML
    private void onClose() {
        closeButton.getScene().getWindow().hide();
    }
}
