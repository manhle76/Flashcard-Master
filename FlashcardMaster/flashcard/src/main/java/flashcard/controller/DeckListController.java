package flashcard.controller;

import flashcard.model.Deck;
import flashcard.model.FlashCardApp;
import flashcard.model.ModelListener;
import flashcard.view.DeckCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

/** Main screen: search box, "Create deck", and the list of deck cards. */
public class DeckListController {
    @FXML
    private ListView<Deck> deckList;
    @FXML
    private TextField searchField;

    private final FlashCardApp app;
    private final Navigator navigator;
    private final ObservableList<Deck> allDecks = FXCollections.observableArrayList();
    private final ModelListener modelListener = this::refresh;
    private FilteredList<Deck> visibleDecks; // what the list shows (after the search)

    public DeckListController(FlashCardApp app, Navigator navigator) {
        this.app = app;
        this.navigator = navigator;
    }

    /**
     * JavaFX calls this after the FXML is loaded and the @FXML fields are filled.
     */
    @FXML
    private void initialize() {
        visibleDecks = new FilteredList<>(allDecks, deck -> true);
        deckList.setItems(visibleDecks);
        deckList.setCellFactory(
                list -> new DeckCell(this::accentOf, this::openCards, this::editDeck, this::deleteDeck));
        searchField.textProperty().addListener((obs, oldText, newText) -> applyFilter(newText));

        app.addListener(modelListener); // OBSERVER: redraw whenever the model changes
        refresh();
    }

    /**
     * Reloads the decks from the model and redraws the cards (card counts may have
     * changed).
     */
    private void refresh() {
        allDecks.setAll(app.getDecks());
        applyFilter(searchField.getText());
        deckList.refresh();
    }

    private void applyFilter(String text) {
        String query = text == null ? "" : text.trim().toLowerCase();
        visibleDecks.setPredicate(deck -> query.isEmpty()
                || deck.getName().toLowerCase().contains(query)
                || deck.getDescription().toLowerCase().contains(query));
    }

    /**
     * The colour of a deck follows its position in the full list, so it does not
     * change while searching.
     */
    private int accentOf(Deck deck) {
        return Math.max(0, allDecks.indexOf(deck));
    }

    // ------------------------------------------------------------------ actions

    @FXML
    private void onCreateDeck() {
        navigator.showCreateDeck();
    }

    @FXML
    private void onAbout() {
        navigator.showAbout();
    }

    @FXML
    private void onLogout() {
        navigator.logout();
    }

    private void openCards(Deck deck) {
        navigator.showCardList(deck);
    }

    private void editDeck(Deck deck) {
        navigator.showEditDeck(deck);
    }

    private void deleteDeck(Deck deck) {
        if (navigator.confirm("Delete \"" + deck.getName() + "\" and all its cards? This cannot be undone.")) {
            app.deleteDeck(deck);
        }
    }
}
