package flashcard.model;

/**
 * STRATEGY pattern: decides when a rated card comes back in a study round.
 * A new rule (for example "VERY_HARD") can be added without touching
 * StudySession.
 */
@FunctionalInterface
public interface RequeueStrategy {

    /** Returned when the card must not be shown again in this round. */
    int NEVER = -1;

    /**
     * @param cardsRemaining how many other cards are still waiting in the round
     * @return how many of those cards are shown first, from 0 to
     *         cardsRemaining, or NEVER
     */
    int offset(int cardsRemaining);
}
