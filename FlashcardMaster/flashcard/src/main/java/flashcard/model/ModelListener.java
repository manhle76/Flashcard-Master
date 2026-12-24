package flashcard.model;

/**
 * OBSERVER pattern: a view registers one of these in FlashCardApp and is
 * told whenever the data changes, so it can redraw itself. The model never
 * knows which screens are listening.
 */
@FunctionalInterface
public interface ModelListener {
    void modelChanged();
}
