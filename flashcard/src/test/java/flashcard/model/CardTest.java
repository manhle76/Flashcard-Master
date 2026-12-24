package flashcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CardTest {

    @Test
    void trimsTheTextOfBothSides() {
        Card card = new Card("  What is OOP?  ", "  Objects.\n");
        assertEquals("What is OOP?", card.getQuestion());
        assertEquals("Objects.", card.getAnswer());
    }

    @Test
    void rejectsAnEmptyQuestion() {
        ValidationException e = assertThrows(ValidationException.class, () -> new Card("   ", "answer"));
        assertEquals("The question cannot be empty.", e.getMessage());
    }

    @Test
    void rejectsANullAnswer() {
        assertThrows(ValidationException.class, () -> new Card("question", null));
    }

    @Test
    void aFailedEditLeavesTheCardUnchanged() {
        Card card = new Card("old question", "old answer");

        assertThrows(ValidationException.class, () -> card.edit("new question", " "));

        assertEquals("old question", card.getQuestion());
        assertEquals("old answer", card.getAnswer());
    }

    @Test
    void editChangesBothSides() {
        Card card = new Card("q", "a");
        card.edit("new q", "new a");
        assertEquals("new q", card.getQuestion());
        assertEquals("new a", card.getAnswer());
    }
}
