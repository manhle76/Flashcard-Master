package flashcard.controller;

/**
 * Implemented by a controller that must clean up when its window closes, for
 * example by unregistering from the model. The navigator calls it.
 */
public interface Disposable {
    void dispose();
}
