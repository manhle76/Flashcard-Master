
package flashcard.controller;

import flashcard.model.PasswordHasher;
import flashcard.model.User;
import flashcard.model.UserManager;
import flashcard.persistence.InMemoryUserRepository;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class AuthControllerTest {

    private AuthController controller;
    private UserManager users;
    private AtomicReference<User> startedUser;

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            Platform.runLater(latch::countDown);
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS),
                "JavaFX toolkit should start");

        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void setUp() throws Exception {
        users = new UserManager(
                new InMemoryUserRepository(),
                new PasswordHasher(1)
        );

        startedUser = new AtomicReference<>();

        runOnFxThread(() -> {
            controller = new AuthController(users, startedUser::set);

            setField("loginPane", new VBox());
            setField("signUpPane", new VBox());

            setField("loginUserField", new TextField());
            setField("loginPassField", new PasswordField());
            setField("loginMessageLabel", new Label());

            setField("signUpUserField", new TextField());
            setField("signUpPassField", new PasswordField());
            setField("signUpConfirmField", new PasswordField());
            setField("signUpMessageLabel", new Label());
        });
    }

    private void setField(String name, Object value) {
        try {
            Field field = AuthController.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(controller, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Object getField(String name) throws Exception {
        Field field = AuthController.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(controller);
    }

    private void callMethod(String name) throws Exception {
        Method method = AuthController.class.getDeclaredMethod(name);
        method.setAccessible(true);
        method.invoke(controller);
    }

    private void runOnFxThread(Runnable action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable e) {
                failure.set(e);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(10, TimeUnit.SECONDS),
                "JavaFX operation should finish");

        if (failure.get() != null) {
            throw new AssertionError(
                    "JavaFX test failed", failure.get());
        }
    }

    @Test
    void handleLogin_showsErrorWhenFieldsAreEmpty() throws Exception {
        runOnFxThread(() -> {
            try {
                callMethod("handleLogin");

                Label message = (Label) getField("loginMessageLabel");

                assertEquals("Please fill in all fields.",
                        message.getText());

                assertEquals(Color.RED, message.getTextFill());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void handleLogin_showsErrorWhenCredentialsAreIncorrect()
            throws Exception {

        runOnFxThread(() -> {
            try {
                ((TextField) getField("loginUserField"))
                        .setText("unknownUser");

                ((PasswordField) getField("loginPassField"))
                        .setText("wrongPassword");

                callMethod("handleLogin");

                Label message = (Label) getField("loginMessageLabel");

                assertEquals("Invalid username or password.",
                        message.getText());

                assertEquals(Color.RED, message.getTextFill());

                assertNull(startedUser.get());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void handleLogin_startsSessionWhenCredentialsAreCorrect()
            throws Exception {

        User registered = users.register("testUser", "password123");

        runOnFxThread(() -> {
            try {
                ((TextField) getField("loginUserField"))
                        .setText("testUser");

                ((PasswordField) getField("loginPassField"))
                        .setText("password123");

                callMethod("handleLogin");

                assertSame(registered, startedUser.get());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void handleSignUp_showsErrorWhenFieldsAreEmpty()
            throws Exception {

        runOnFxThread(() -> {
            try {
                callMethod("handleSignUp");

                Label message = (Label) getField("signUpMessageLabel");

                assertEquals("Please fill in all fields.",
                        message.getText());

                assertEquals(Color.RED, message.getTextFill());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void handleSignUp_showsErrorWhenPasswordsDoNotMatch()
            throws Exception {

        runOnFxThread(() -> {
            try {
                ((TextField) getField("signUpUserField"))
                        .setText("testUser");

                ((PasswordField) getField("signUpPassField"))
                        .setText("password123");

                ((PasswordField) getField("signUpConfirmField"))
                        .setText("differentPassword");

                callMethod("handleSignUp");

                Label message = (Label) getField("signUpMessageLabel");

                assertEquals("Passwords do not match.",
                        message.getText());

                assertEquals(Color.RED, message.getTextFill());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void handleSignUp_registersAccountWhenInputIsValid()
            throws Exception {

        runOnFxThread(() -> {
            try {
                ((TextField) getField("signUpUserField"))
                        .setText("newUser");

                ((PasswordField) getField("signUpPassField"))
                        .setText("password123");

                ((PasswordField) getField("signUpConfirmField"))
                        .setText("password123");

                callMethod("handleSignUp");

                Label message = (Label) getField("signUpMessageLabel");

                assertEquals(
                        "Account created! You can now log in.",
                        message.getText());

                assertEquals(
                        Color.web("#2e7d32"),
                        message.getTextFill());

                assertNotNull(users.login("newUser", "password123"));

                assertEquals("",
                        ((PasswordField) getField("signUpPassField"))
                                .getText());

                assertEquals("",
                        ((PasswordField) getField("signUpConfirmField"))
                                .getText());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void showSignUp_displaysSignUpPane() throws Exception {
        runOnFxThread(() -> {
            try {
                callMethod("showSignUp");

                assertTrue(
                        ((VBox) getField("signUpPane")).isVisible());

                assertFalse(
                        ((VBox) getField("loginPane")).isVisible());

                assertEquals("",
                        ((Label) getField("loginMessageLabel"))
                                .getText());

                assertEquals("",
                        ((Label) getField("signUpMessageLabel"))
                                .getText());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void showLogin_displaysLoginPane() throws Exception {
        runOnFxThread(() -> {
            try {
                callMethod("showLogin");

                assertTrue(
                        ((VBox) getField("loginPane")).isVisible());

                assertFalse(
                        ((VBox) getField("signUpPane")).isVisible());

                assertEquals("",
                        ((Label) getField("loginMessageLabel"))
                                .getText());

                assertEquals("",
                        ((Label) getField("signUpMessageLabel"))
                                .getText());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}
