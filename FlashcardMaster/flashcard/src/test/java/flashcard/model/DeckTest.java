package flashcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DeckTest {

    @Test
    void needsAName() {
        assertThrows(ValidationException.class, () -> new Deck("  ", "desc"));
        assertThrows(ValidationException.class, () -> new Deck(null, "desc"));
    }

    @Test
    void aMissingDescriptionBecomesAnEmptyString() {
        assertEquals("", new Deck("Java", null).getDescription());
    }

    @Test
    void rejectsADescriptionThatIsTooLong() {
        String tooLong = "x".repeat(Deck.MAX_DESCRIPTION_LENGTH + 1);
        assertThrows(ValidationException.class, () -> new Deck("Java", tooLong));
        // exactly the maximum is fine
        new Deck("Java", "x".repeat(Deck.MAX_DESCRIPTION_LENGTH));
    }

    @Test
    void theCardListCannotBeChangedFromOutside() {
        Deck deck = new Deck("Java", "");
        assertThrows(UnsupportedOperationException.class, () -> deck.getCards().add(new Card("q", "a")));
    }

    @Test
    void twoCardsWithTheSameTextAreStillTwoDifferentCards() {
        Deck deck = new Deck("Math", "");
        Card first = new Card("1", "1");
        Card second = new Card("1", "1");
        deck.addCard(first);
        deck.addCard(second);

        assertTrue(deck.removeCard(second));

        assertEquals(1, deck.size());
        assertSame(first, deck.getCards().get(0));
        assertFalse(deck.contains(second));
    }

    @Test
    void removingACardThatIsNotInTheDeckReturnsFalse() {
        Deck deck = new Deck("Java", "");
        assertFalse(deck.removeCard(new Card("q", "a")));
    }
}
