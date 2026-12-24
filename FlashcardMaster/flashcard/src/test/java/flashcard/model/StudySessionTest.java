package flashcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StudySessionTest {

    /** A deck whose cards have the questions "A", "B", "C", ... */
    private static Deck deckWith(String... questions) {
        Deck deck = new Deck("Test", "");
        for (String question : questions) {
            deck.addCard(new Card(question, "answer of " + question));
        }
        return deck;
    }

    private static String current(StudySession session) {
        return session.current().getQuestion();
    }

    @Test
    void anEmptyDeckIsFinishedAtOnceInsteadOfCrashing() {
        StudySession session = new StudySession(deckWith());

        assertTrue(session.isFinished());
        assertEquals(0, session.getTotal());
        assertThrows(IllegalStateException.class, session::current);
    }

    @Test
    void easyEverywhereFinishesTheRound() {
        StudySession session = new StudySession(deckWith("A", "B", "C"));

        session.rate(Difficulty.EASY);
        session.rate(Difficulty.EASY);
        assertFalse(session.isFinished());
        session.rate(Difficulty.EASY);

        assertTrue(session.isFinished());
        assertEquals(3, session.getMastered());
        assertEquals(3, session.getTotal());
    }

    @Test
    void mediumShowsTheCardAgainAfterAllTheOthers() {
        StudySession session = new StudySession(deckWith("A", "B", "C"));

        session.rate(Difficulty.MEDIUM); // A goes to the end
        assertEquals("B", current(session));
        session.rate(Difficulty.EASY);
        assertEquals("C", current(session));
        session.rate(Difficulty.EASY);
        assertEquals("A", current(session));
    }

    @Test
    void hardShowsTheCardAgainHalfWayThroughTheRest() {
        StudySession session = new StudySession(deckWith("A", "B", "C", "D"));

        session.rate(Difficulty.HARD); // 3 cards left, so A comes back after 1 of them: B A C D
        assertEquals("B", current(session));
        session.rate(Difficulty.EASY);
        assertEquals("A", current(session));
        session.rate(Difficulty.EASY);
        assertEquals("C", current(session));
    }

    @Test
    void hardWithOnlyOneOtherCardDoesNotRepeatTheSameCardStraightAway() {
        StudySession session = new StudySession(deckWith("A", "B"));

        session.rate(Difficulty.HARD);

        assertEquals("B", current(session));
    }

    @Test
    void ratingTheLastCardHardOrMediumShowsItAgain() {
        StudySession session = new StudySession(deckWith("A"));

        session.rate(Difficulty.HARD);
        assertEquals("A", current(session));
        session.rate(Difficulty.MEDIUM);
        assertEquals("A", current(session));
        session.rate(Difficulty.EASY);
        assertTrue(session.isFinished());
    }

    @Test
    void masteredNeverPassesTheTotal() {
        StudySession session = new StudySession(deckWith("A", "B"));
        session.rate(Difficulty.HARD);
        session.rate(Difficulty.EASY);
        assertEquals(1, session.getMastered());
        assertTrue(session.getMastered() < session.getTotal());
    }

    @Test
    void aDeletedCardIsNotShownAgainEvenIfItWasPutBackInTheQueue() {
        Deck deck = deckWith("A", "B");
        Card a = deck.getCards().get(0);
        StudySession session = new StudySession(deck);

        session.rate(Difficulty.MEDIUM); // queue is now B, A
        session.rate(Difficulty.MEDIUM); // queue is now A, B   (B goes to the end)
        session.discard(a);

        assertEquals("B", current(session));
        assertEquals(1, session.getTotal());
        session.rate(Difficulty.EASY);
        assertTrue(session.isFinished());
    }

    @Test
    void discardingTheOnlyCardFinishesTheRound() {
        Deck deck = deckWith("A");
        StudySession session = new StudySession(deck);

        session.discard(session.current());

        assertTrue(session.isFinished());
        assertEquals(0, session.getTotal());
    }

    @Test
    void discardingACardThatIsNotQueuedChangesNothing() {
        StudySession session = new StudySession(deckWith("A", "B"));

        session.discard(new Card("other", "other"));

        assertEquals(2, session.getTotal());
        assertEquals("A", current(session));
    }

    @Test
    void theSessionWorksOnACopyOfTheDeck() {
        Deck deck = deckWith("A", "B");
        StudySession session = new StudySession(deck);

        session.rate(Difficulty.EASY);

        assertEquals(2, deck.size());
    }

    @Test
    void ratingNullStrategyThrowsNullPointerException() {
        StudySession session = new StudySession(deckWith("A"));

        assertThrows(NullPointerException.class, () -> session.rate(null));
    }

    @Test
    void ratingAnAlreadyFinishedSessionThrowsIllegalStateException() {
        StudySession session = new StudySession(deckWith());

        assertThrows(IllegalStateException.class, () -> session.rate(Difficulty.EASY));
    }

    @Test
    void customStrategyInsertsCardAtReturnedOffset() {
        StudySession session = new StudySession(deckWith("A", "B", "C", "D"));

        session.rate(remaining -> 2); // 3 cards left -> [B, C, A, D]
        assertEquals("B", current(session));
        session.rate(Difficulty.EASY);
        assertEquals("C", current(session));
        session.rate(Difficulty.EASY);
        assertEquals("A", current(session));
    }
}
