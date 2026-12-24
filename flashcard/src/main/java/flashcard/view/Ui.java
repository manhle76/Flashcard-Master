package flashcard.view;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

/** Small JavaFX helpers shared by the controllers (one copy instead of five). */
public final class Ui {

    private Ui() {
    }

    /** Shows or hides a node. A hidden node also takes no space in the layout. */
    public static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    /** Shows a (red) message under a form. */
    public static void showMessage(Label label, String message) {
        label.setText(message);
        setShown(label, true);
    }

    public static void hideMessage(Label label) {
        setShown(label, false);
    }

    /** Shows an error dialog. Used where no navigator exists yet (start-up, unexpected errors). */
    public static void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).showAndWait();
    }

    /** Closes the window that contains the given node. */
    public static void closeWindowOf(Node node) {
        node.getScene().getWindow().hide();
    }
}
