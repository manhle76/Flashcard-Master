package flashcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * One round of studying a deck. It owns the queue of cards still to show, so the
 * controller does not need any index arithmetic.
 *
 * The head of the queue is the current card. Rating it removes it and, unless
 * it was EASY, puts it back where its Difficulty says.
 *
 * This class has no JavaFX code, so it can be unit-tested on its own.
 */
public class StudySession {
    private final List<Card> queue;
    private int total;
    private int mastered;

    public StudySession(Deck deck) {
        this.queue = new ArrayList<>(deck.getCards());
        this.total = queue.size();
    }

    public boolean isFinished() {
        return queue.isEmpty();
    }

    /** @throws IllegalStateException if the session is already finished */
    public Card current() {
        if (queue.isEmpty()) {
            throw new IllegalStateException("The study session is finished.");
        }
        return queue.get(0);
    }

    /** Rates the current card and moves on to the next one. */
    public void rate(RequeueStrategy strategy) {
        Objects.requireNonNull(strategy, "strategy");
        Card card = current();
        queue.remove(0);
        int offset = strategy.offset(queue.size());
        if (offset == RequeueStrategy.NEVER) {
            mastered++;
        } else {
            queue.add(offset, card);
        }
    }

    /**
     * Removes a card that was deleted from its deck so it is never shown again,
     * even if it had been put back in the queue after a MEDIUM or HARD rating.
     */
    public void discard(Card card) {
        boolean removed = queue.removeIf(queued -> queued == card);
        if (removed) {
            total--;
        }
    }

    /** Number of different cards in this round (goes down if a card is deleted). */
    public int getTotal() {
        return total;
    }

    /** Number of cards already rated EASY. */
    public int getMastered() {
        return mastered;
    }
}
