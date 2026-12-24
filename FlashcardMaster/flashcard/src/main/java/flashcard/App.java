package flashcard;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import flashcard.controller.AuthController;
import flashcard.model.AppException;
import flashcard.model.FlashCardApp;
import flashcard.model.PasswordHasher;
import flashcard.model.RepositoryException;
import flashcard.model.User;
import flashcard.model.UserManager;
import flashcard.persistence.DataFolder;
import flashcard.persistence.JsonDeckRepository;
import flashcard.persistence.JsonUserRepository;
import flashcard.view.Ui;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The composition root: the only place that knows which concrete classes are
 * used. It builds the objects and connects them:
 *
 *
 * login screen  -> UserManager -> JsonUserRepository      (accounts)
 * after login   -> FlashCardApp -> JsonDeckRepository     (that user's decks)
 *               -> FxNavigator -> screens
 *
 *
 * To use a database instead of files, only this class changes.
 */
public class    App extends Application {
    private static final String LOGIN_VIEW = "/view/AuthView.fxml";

    private Stage stage;
    private Path dataFolder;
    private UserManager users;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.dataFolder = DataFolder.choose();

        try {
            users = new UserManager(new JsonUserRepository(dataFolder.resolve(DataFolder.USERS_FILE)),
                    new PasswordHasher());
        } catch (RepositoryException e) {
            // Do not start: with a damaged file the next save would overwrite it.
            Ui.showError(e.getMessage() + "\n\nNothing was changed. Fix or move that file, then start the app again.");
            Platform.exit();
            return;
        }

        // One place that tells the user about unexpected errors (for example "disk full" while saving).
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            Platform.runLater(() -> Ui.showError(describe(error)));
        });

        showLogin();
        stage.show();
    }

    /** Shows the login / sign-up screen. */
    private void showLogin() {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(LOGIN_VIEW));
        loader.setControllerFactory(type -> new AuthController(users, this::startSession));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + LOGIN_VIEW, e);
        }
        stage.setTitle("Flashcard Application - Log in");
        stage.setScene(new Scene(root));
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    /**
     * Called by the login screen after a successful login. Builds the model for
     * this user (each user has their own deck file) and shows the main window.
     */
    private void startSession(User user) {
        Path deckFile = dataFolder.resolve("decks").resolve("user-" + user.getUsername() + ".json");
        FlashCardApp model;
        try {
            model = new FlashCardApp(new JsonDeckRepository(deckFile));
        } catch (RepositoryException e) {
            users.logout(); // the login screen shows the message and stays open
            throw e;
        }
        new FxNavigator(model, this::logout).showMainWindow(stage);
        stage.setTitle("Flashcard Application - " + user.getUsername());
    }

    private void logout() {
        users.logout();
        showLogin();
    }

    /**
     * JavaFX wraps errors thrown inside button handlers in an InvocationTargetException,
     * so look through the "caused by" chain for the message that really helps.
     */
    private static String describe(Throwable error) {
        Throwable root = error;
        Throwable current = error;
        for (int depth = 0; current != null && depth < 10; depth++) {
            if (current instanceof AppException) {
                return current.getMessage(); // written for the user
            }
            root = current;
            current = current.getCause();
        }
        String detail = root.getMessage() == null ? "" : ": " + root.getMessage();
        return "Something went wrong: " + root.getClass().getName() + detail;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
