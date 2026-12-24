module flashcard {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;

    // JavaFX starts flashcard.App
    exports flashcard;

    // FXMLLoader fills the private @FXML fields and calls the private handlers
    opens flashcard.controller to javafx.fxml;
}
