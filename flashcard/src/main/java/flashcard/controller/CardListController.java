package flashcard.controller;

import flashcard.model.Card;
import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import flashcard.model.ModelListener;
import flashcard.view.Ui;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

/** All the cards of one deck: questions on the left, the selected answer on the right. */
public class CardListController implements Disposable {
    // names must match fx:id in CardListView.fxml
    @FXML
    private Label deckNameLabel, questionsLabel, answerLabel;
    @FXML
    private ListView<Card> cardList;
    @FXML
    private Button studyButton, editButton;

    private final FlashCardApp app;
    private final Navigator navigator;
    private final Deck deck;
    private final ModelListener modelListener = this::refresh;

    public CardListController(FlashCardApp app, Navigator navigator, Deck deck) {
        this.app = app;
        this.navigator = navigator;
        this.deck = deck;
    }

    @FXML
    private void initialize() {
        deckNameLabel.setText(deck.getName());

        // each row shows the question of its card; double-click a row to edit it
        cardList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Card card, boolean empty) {
                super.updateItem(card, empty);
                boolean blank = empty || card == null;
                setText(blank ? null : card.getQuestion());
                if (blank) {
                    setOnMouseClicked(null);
                } else {
                    setOnMouseClicked(e -> {
                        if (e.getClickCount() == 2) {
                            editSelected();
                        }
                    });
                }
            }
        });

        // show the answer of whichever question is selected
        cardList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldCard, newCard) -> showAnswer(newCard));

        // Edit only works when a question is selected
        editButton.disableProperty().bind(cardList.getSelectionModel().selectedItemProperty().isNull());

        app.addListener(modelListener); // OBSERVER: stays up to date while Add/Edit/Study windows change the deck
        refresh();
    }

    @Override
    public void dispose() {
        app.removeListener(modelListener);
    }

    private void refresh() {
        Card previous = cardList.getSelectionModel().getSelectedItem();

        cardList.getItems().setAll(deck.getCards());
        cardList.refresh(); // redraw edited question texts
        questionsLabel.setText("Questions (" + deck.size() + ")");
        studyButton.setDisable(deck.isEmpty());

        // keep the same question selected if it still exists
        if (previous != null && deck.contains(previous)) {
            cardList.getSelectionModel().select(previous);
        } else if (!deck.isEmpty()) {
            cardList.getSelectionModel().selectFirst();
        }
        showAnswer(cardList.getSelectionModel().getSelectedItem());
    }

    private void showAnswer(Card card) {
        if (card != null) {
            answerLabel.setText(card.getAnswer());
        } else if (deck.isEmpty()) {
            answerLabel.setText("No flashcards in this deck yet.");
        } else {
            answerLabel.setText("Select a flashcard to see its answer.");
        }
    }

    // ------------------------------------------------------------------ actions

    @FXML
    private void onAddCard() {
        navigator.showAddCard(deck);
    }

    @FXML
    private void onEditCard() {
        editSelected();
    }

    private void editSelected() {
        Card selected = cardList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            navigator.showEditCard(deck, selected);
        }
    }

    @FXML
    private void onStudy() {
        if (!deck.isEmpty()) {
            navigator.showStudy(deck);
        }
    }

    @FXML
    private void onBackCard() {
        Ui.closeWindowOf(cardList);
    }
}
