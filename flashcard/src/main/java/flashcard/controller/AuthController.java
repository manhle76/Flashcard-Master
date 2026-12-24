package flashcard.controller;

import flashcard.model.AppException;
import flashcard.model.User;
import flashcard.model.UserManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * The login / sign-up screen. It only reads the fields and shows messages. The
 * account rules (name format, password length, duplicates) are in
 * {@link UserManager}, and what happens after a successful login is decided by
 * the {@link SessionStarter} it is given. It creates neither of them itself.
 */
public class AuthController {
    private static final String SUCCESS_COLOR = "#2e7d32";

    @FXML
    private StackPane rootPane;
    @FXML
    private VBox loginPane, signUpPane;
    @FXML
    private TextField loginUserField, signUpUserField;
    @FXML
    private PasswordField loginPassField, signUpPassField, signUpConfirmField;
    @FXML
    private Label loginMessageLabel, signUpMessageLabel;

    private final UserManager users;
    private final SessionStarter sessionStarter;

    public AuthController(UserManager users, SessionStarter sessionStarter) {
        this.users = users;
        this.sessionStarter = sessionStarter;
    }

    @FXML
    private void initialize() {
        Image image = new Image(getClass().getResourceAsStream("/view/flashcard.jpg"));
        BackgroundSize size = new BackgroundSize(100, 100, true, true, false, true);
        rootPane.setBackground(new Background(new BackgroundImage(image, BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, size)));
        loginPane.setAlignment(Pos.CENTER);
        signUpPane.setAlignment(Pos.CENTER);
    }

    // ------------------------------------------------------------------ actions

    @FXML
    private void handleLogin() {
        String username = loginUserField.getText();
        String password = loginPassField.getText();
        if (username.isBlank() || password.isEmpty()) {
            showMessage(loginMessageLabel, "Please fill in all fields.", false);
            return;
        }
        try {
            User user = users.login(username, password);
            sessionStarter.start(user); // opens the main window; this screen is replaced
        } catch (AppException e) {
            showMessage(loginMessageLabel, e.getMessage(), false);
        }
    }

    @FXML
    private void handleSignUp() {
        String username = signUpUserField.getText();
        String password = signUpPassField.getText();
        if (username.isBlank() || password.isEmpty() || signUpConfirmField.getText().isEmpty()) {
            showMessage(signUpMessageLabel, "Please fill in all fields.", false);
            return;
        }
        if (!password.equals(signUpConfirmField.getText())) {
            showMessage(signUpMessageLabel, "Passwords do not match.", false);
            return;
        }
        try {
            users.register(username, password);
        } catch (AppException e) {
            showMessage(signUpMessageLabel, e.getMessage(), false);
            return;
        }
        showMessage(signUpMessageLabel, "Account created! You can now log in.", true);
        signUpPassField.clear();
        signUpConfirmField.clear();
    }

    @FXML
    private void showSignUp() {
        switchTo(signUpPane, loginPane);
    }

    @FXML
    private void showLogin() {
        switchTo(loginPane, signUpPane);
    }

    // ------------------------------------------------------------------ helpers

    private void switchTo(VBox shown, VBox hidden) {
        hidden.setVisible(false);
        shown.setVisible(true);
        loginMessageLabel.setText("");
        signUpMessageLabel.setText("");
    }

    private void showMessage(Label label, String text, boolean success) {
        label.setText(text);
        label.setTextFill(success ? Color.web(SUCCESS_COLOR) : Color.RED);
    }
}
