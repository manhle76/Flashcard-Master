package flashcard.model;

/**
 * The rating a student gives after seeing the answer. Each constant is its own
 * RequeueStrategy. (constant-specific behaviour instead of if/else chains).
 *
 */
public enum Difficulty implements RequeueStrategy {

    /** Known: the card is finished for this round. */
    EASY {
        @Override
        public int offset(int cardsRemaining) {
            return NEVER;
        }
    },

    /** Shown again after all the cards that are still waiting. */
    MEDIUM {
        @Override
        public int offset(int cardsRemaining) {
            return cardsRemaining;
        }
    },

    /** Shown again about half way through the cards that are still waiting. */
    HARD {
        @Override
        public int offset(int cardsRemaining) {
            return Math.min(cardsRemaining, Math.max(1, cardsRemaining / 2));
        }
    }
}
