package flashcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    // a small iteration count keeps the tests fast; the real app uses the default
    private final PasswordHasher hasher = new PasswordHasher(4);

    @Test
    void theCorrectPasswordMatchesAndAWrongOneDoesNot() {
        String stored = hasher.hash("secret");

        assertTrue(hasher.matches("secret", stored));
        assertFalse(hasher.matches("Secret", stored));
        assertFalse(hasher.matches("secret ", stored));
    }

    @Test
    void thePasswordItselfIsNotInTheStoredText() {
        String stored = hasher.hash("secret");

        assertFalse(stored.contains("secret"));
        assertEquals(3, stored.split("\\$").length); // iterations$salt$hash
    }

    @Test
    void theSamePasswordGivesADifferentStoredTextEveryTime() {
        assertFalse(hasher.hash("secret").equals(hasher.hash("secret"))); // random salt
    }

    @Test
    void storedTextCanBeCheckedByAHasherWithOtherSettings() {
        String stored = hasher.hash("secret");

        assertTrue(new PasswordHasher(50).matches("secret", stored)); // the iteration count is part of the text
    }

    @Test
    void emptyNullAndDamagedInputNeverMatchAndNeverCrash() {
        String stored = hasher.hash("secret");

        assertFalse(hasher.matches("", stored));
        assertFalse(hasher.matches(null, stored));
        assertFalse(hasher.matches("secret", null));
        assertFalse(hasher.matches("secret", ""));
        assertFalse(hasher.matches("secret", "garbage"));
        assertFalse(hasher.matches("secret", "4$@@@$@@@"));
        assertFalse(hasher.matches("secret", "many$aaaa$bbbb"));
    }

    @Test
    void rejectsAnInvalidIterationCount() {
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(0));
    }
}
