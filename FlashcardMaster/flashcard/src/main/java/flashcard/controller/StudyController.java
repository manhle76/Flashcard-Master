package flashcard.controller;

import flashcard.model.*;
import flashcard.view.Ui;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * The study screen. It only translates clicks into calls on the
 * {@link StudySession} and draws the session's state. The rules of studying
 * (what to show next, when a card comes back) are in the model.
 */
public class StudyController {
    // names must match fx:id in StudyView.fxml
    @FXML
    private Label deckNameLabel, progressLabel, questionLabel, answerLabel, finishedSummaryLabel;
    @FXML
    private VBox answerBox, finishedBox;
    @FXML
    private HBox ratingBox;
    @FXML
    private GridPane buttonRow;
    @FXML
    private Button showAnswerButton, doneButton;
    @FXML
    private ScrollPane cardScroll;

    private final Navigator navigator;
    private final Deck deck;
    private StudySession session;

    public StudyController(Navigator navigator, Deck deck) {
        this.navigator = navigator;
        this.deck = deck;
    }

    @FXML
    private void initialize() {
        deckNameLabel.setText(deck.getName());
        startSession();
    }

    private void startSession() {
        session = new StudySession(deck);
        Ui.setShown(finishedBox, false);
        Ui.setShown(cardScroll, true);
        Ui.setShown(buttonRow, true);
        setAnswerVisible(false);
        showCurrentCard();
    }

    // ------------------------------------------------------------------ drawing

    private void showCurrentCard() {
        if (session.isFinished()) {
            showFinished();
            return;
        }
        Card card = session.current();
        progressLabel.setText((session.getMastered() + 1) + " of " + session.getTotal());
        questionLabel.setText(card.getQuestion());
        answerLabel.setText(card.getAnswer());
    }

    private void showFinished() {
        int studied = session.getTotal();
        finishedSummaryLabel.setText("You studied " + studied + (studied == 1 ? " card." : " cards."));
        progressLabel.setText("Done");
        Ui.setShown(cardScroll, false);
        Ui.setShown(buttonRow, false);
        Ui.setShown(finishedBox, true);
    }

    private void setAnswerVisible(boolean visible) {
        Ui.setShown(answerBox, visible);
        Ui.setShown(ratingBox, visible);
        Ui.setShown(showAnswerButton, !visible);
    }

    // ------------------------------------------------------------------ actions

    @FXML
    private void onShowAnswer() {
        setAnswerVisible(true);
    }

    @FXML
    private void onHard() {
        rate(Difficulty.HARD);
    }

    @FXML
    private void onMedium() {
        rate(Difficulty.MEDIUM);
    }

    @FXML
    private void onEasy() {
        rate(Difficulty.EASY);
    }


    private void rate(RequeueStrategy strategy) {
        session.rate(strategy);
        setAnswerVisible(false);
        showCurrentCard();
    }

    @FXML
    private void onEdit() {
        Card card = session.current();
        navigator.showEditCard(deck, card); // returns when the dialog is closed

        if (!deck.contains(card)) { // the card was deleted in the dialog
            session.discard(card);
            setAnswerVisible(false);
        }
        showCurrentCard(); // shows the edited text, the next card, or the finished box
    }

    @FXML
    private void onStudyAgain() {
        startSession();
    }

    @FXML
    private void onDone() {
        Ui.closeWindowOf(doneButton);
    }
}
