package flashcard.view;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;

import flashcard.model.Deck;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuItem;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * How one deck looks in the deck list (a coloured card with a card-count
 * button, an edit button, an Add button and a delete button).
 *
 * This is pure view code. It does not know what "open", "add" or "delete"
 * mean; the controller passes those actions in, so the controller stays small
 * and this class has a single job.
 */
public class DeckCell extends ListCell<Deck> {
    private static final int ACCENT_COLOURS = 3; // accent-0 blue, accent-1 green, accent-2 amber

    private final ToIntFunction<Deck> accentOf;
    private final Consumer<Deck> onOpen;
    private final Consumer<Deck> onEdit;
    private final Consumer<Deck> onDelete;

    public DeckCell(ToIntFunction<Deck> accentOf, Consumer<Deck> onOpen, Consumer<Deck> onEdit,
            Consumer<Deck> onDelete) {
        this.accentOf = accentOf;
        this.onOpen = onOpen;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    }

    @Override
    protected void updateItem(Deck deck, boolean empty) {
        super.updateItem(deck, empty);
        setText(null);

        if (empty || deck == null) {
            setGraphic(null);
            setContextMenu(null);
            setOnMouseClicked(null);
            return;
        }

        HBox card = buildCard(deck);
        card.prefWidthProperty().bind(widthProperty().subtract(10)); // fill the row
        setGraphic(card);

        // double-click the card to see all of its flashcards
        setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                onOpen.accept(deck);
            }
        });

        // right-click menu
        MenuItem view = new MenuItem("View cards");
        view.setOnAction(e -> onOpen.accept(deck));
        MenuItem edit = new MenuItem("Edit name and description");
        edit.setOnAction(e -> onEdit.accept(deck));
        MenuItem delete = new MenuItem("Delete deck");
        delete.setOnAction(e -> onDelete.accept(deck));
        setContextMenu(new ContextMenu(view, edit, delete));
    }

    private HBox buildCard(Deck deck) {
        Region strip = new Region();
        strip.getStyleClass().add("deck-strip");
        strip.setMinWidth(6);
        strip.setPrefWidth(6);
        strip.setMaxWidth(6);

        Label title = new Label(deck.getName());
        title.getStyleClass().add("deck-title");

        Label description = new Label(deck.getDescription().isBlank() ? "No description" : deck.getDescription());
        description.setWrapText(false);
        description.setTextOverrun(OverrunStyle.ELLIPSIS);
        description.setMaxWidth(Double.MAX_VALUE);

        VBox texts = new VBox(2, title, description);
        texts.setMinWidth(0);
        texts.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(texts, Priority.ALWAYS);

        // the card count doubles as the "View cards" button
        int count = deck.size();
        Button pill = new Button(count + (count == 1 ? " card" : " cards") + "  \u203A");
        pill.getStyleClass().add("deck-pill");
        pill.setTooltip(new Tooltip("View cards"));
        pill.setFocusTraversable(false);
        pill.setOnAction(e -> onOpen.accept(deck));
        pill.setMinWidth(Region.USE_PREF_SIZE);

        Button edit = new Button("\u270E");
        edit.getStyleClass().add("btn-mini-edit");
        edit.setTooltip(new Tooltip("Edit name and description"));
        edit.setFocusTraversable(false);
        edit.setOnAction(e -> onEdit.accept(deck));
        edit.setMinWidth(Region.USE_PREF_SIZE);

        Button delete = new Button("\u2715");
        delete.getStyleClass().add("btn-mini-delete");
        delete.setTooltip(new Tooltip("Delete deck"));
        delete.setOnAction(e -> onDelete.accept(deck));
        delete.setMinWidth(Region.USE_PREF_SIZE);

        int accent = Math.floorMod(accentOf.applyAsInt(deck), ACCENT_COLOURS);
        HBox card = new HBox(12, strip, texts, pill, edit, delete);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().addAll("deck-card", "accent-" + accent);
        return card;
    }
}
