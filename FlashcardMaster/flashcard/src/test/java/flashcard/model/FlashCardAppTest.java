package flashcard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import flashcard.persistence.InMemoryDeckRepository;

class FlashCardAppTest {
    private InMemoryDeckRepository repository;
    private FlashCardApp app;
    private int notifications;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDeckRepository();
        app = new FlashCardApp(repository);
        notifications = 0;
        app.addListener(() -> notifications++);
    }

    @Test
    void loadsTheSavedDecksWhenItStarts() {
        InMemoryDeckRepository saved = new InMemoryDeckRepository();
        saved.save(List.of(new Deck("Java", "basics")));

        FlashCardApp loaded = new FlashCardApp(saved);

        assertEquals(1, loaded.getDecks().size());
        assertTrue(loaded.findDeck("Java").isPresent());
    }

    @Test
    void createDeckSavesAndNotifiesOnce() {
        app.createDeck("Java", "basics");

        assertEquals(1, repository.getSaveCount());
        assertEquals(1, notifications);
        assertEquals("Java", app.getDecks().get(0).getName());
    }

    @Test
    void aDuplicateDeckNameIsRejectedWithoutSavingOrNotifying() {
        app.createDeck("Java", "");
        int savesBefore = repository.getSaveCount();
        int notificationsBefore = notifications;

        ValidationException e = assertThrows(ValidationException.class, () -> app.createDeck("  Java ", "other"));

        assertEquals("A deck with this name already exists.", e.getMessage());
        assertEquals(savesBefore, repository.getSaveCount());
        assertEquals(notificationsBefore, notifications);
        assertEquals(1, app.getDecks().size());
    }

    @Test
    void decksKeepTheOrderTheyWereCreatedIn() {
        app.createDeck("Zebra", "");
        app.createDeck("Apple", "");
        app.createDeck("Mango", "");

        assertEquals("Zebra", app.getDecks().get(0).getName());
        assertEquals("Apple", app.getDecks().get(1).getName());
        assertEquals("Mango", app.getDecks().get(2).getName());
    }

    @Test
    void addCardSavesAndNotifies() {
        Deck deck = app.createDeck("Java", "");
        int saves = repository.getSaveCount();
        int seen = notifications;

        Card card = app.addCard(deck, "What is OOP?", "Objects");

        assertSame(card, deck.getCards().get(0));
        assertEquals(saves + 1, repository.getSaveCount());
        assertEquals(seen + 1, notifications);
    }

    @Test
    void anInvalidCardIsNotAddedSavedOrAnnounced() {
        Deck deck = app.createDeck("Java", "");
        int saves = repository.getSaveCount();
        int seen = notifications;

        assertThrows(ValidationException.class, () -> app.addCard(deck, "question", "   "));

        assertTrue(deck.isEmpty());
        assertEquals(saves, repository.getSaveCount());
        assertEquals(seen, notifications);
    }

    @Test
    void editCardChangesTheCardSavesAndNotifies() {
        Deck deck = app.createDeck("Java", "");
        Card card = app.addCard(deck, "q", "a");
        int saves = repository.getSaveCount();

        app.editCard(card, "new q", "new a");

        assertEquals("new q", card.getQuestion());
        assertEquals(saves + 1, repository.getSaveCount());
    }

    @Test
    void deleteCardRemovesOnlyThatCard() {
        Deck deck = app.createDeck("Math", "");
        Card first = app.addCard(deck, "1", "1");
        Card second = app.addCard(deck, "1", "1"); // same text, different card

        app.deleteCard(deck, second);

        assertEquals(1, deck.size());
        assertSame(first, deck.getCards().get(0));
    }

    @Test
    void deletingACardThatIsAlreadyGoneDoesNotSaveAgain() {
        Deck deck = app.createDeck("Java", "");
        Card card = app.addCard(deck, "q", "a");
        app.deleteCard(deck, card);
        int saves = repository.getSaveCount();

        app.deleteCard(deck, card);

        assertEquals(saves, repository.getSaveCount());
    }

    @Test
    void editDeckChangesNameAndDescriptionThenSavesAndNotifies() {
        Deck deck = app.createDeck("Java", "old");
        int saves = repository.getSaveCount();
        int seen = notifications;

        app.editDeck(deck, "  Java basics ", "new text");

        assertEquals("Java basics", deck.getName());
        assertEquals("new text", deck.getDescription());
        assertEquals(saves + 1, repository.getSaveCount());
        assertEquals(seen + 1, notifications);
    }

    @Test
    void aRenamedDeckKeepsItsPlaceAndIsFoundByTheNewNameOnly() {
        app.createDeck("One", "");
        Deck middle = app.createDeck("Two", "");
        app.createDeck("Three", "");

        app.editDeck(middle, "Renamed", "");

        assertEquals("One", app.getDecks().get(0).getName());
        assertSame(middle, app.getDecks().get(1));
        assertEquals("Three", app.getDecks().get(2).getName());
        assertTrue(app.findDeck("Renamed").isPresent());
        assertFalse(app.findDeck("Two").isPresent());
    }

    @Test
    void aRenamedDeckCanStillBeChangedAndDeleted() {
        Deck deck = app.createDeck("Old", "");
        app.editDeck(deck, "New", "");

        app.addCard(deck, "q", "a");
        app.deleteDeck(deck);

        assertTrue(app.getDecks().isEmpty());
    }

    @Test
    void renamingToTheNameOfAnotherDeckIsRejectedAndChangesNothing() {
        app.createDeck("Java", "");
        Deck math = app.createDeck("Math", "keep me");
        int saves = repository.getSaveCount();

        ValidationException e = assertThrows(ValidationException.class, () -> app.editDeck(math, "Java", "changed"));

        assertEquals("A deck with this name already exists.", e.getMessage());
        assertEquals("Math", math.getName());
        assertEquals("keep me", math.getDescription());
        assertEquals(saves, repository.getSaveCount());
    }

    @Test
    void theDescriptionCanBeChangedWithoutChangingTheName() {
        Deck deck = app.createDeck("Java", "old");

        app.editDeck(deck, "Java", "new");

        assertEquals("new", deck.getDescription());
        assertEquals(1, app.getDecks().size());
    }

    @Test
    void anInvalidDeckEditLeavesTheDeckUnchanged() {
        Deck deck = app.createDeck("Java", "old");
        int saves = repository.getSaveCount();

        assertThrows(ValidationException.class, () -> app.editDeck(deck, "   ", "new"));
        assertThrows(ValidationException.class,
                () -> app.editDeck(deck, "Other", "x".repeat(Deck.MAX_DESCRIPTION_LENGTH + 1)));

        assertEquals("Java", deck.getName());
        assertEquals("old", deck.getDescription());
        assertEquals(saves, repository.getSaveCount());
    }

    @Test
    void savingAnEditWithNoChangeDoesNotSaveOrNotify() {
        Deck deck = app.createDeck("Java", "same");
        int saves = repository.getSaveCount();
        int seen = notifications;

        app.editDeck(deck, " Java ", "same");

        assertEquals(saves, repository.getSaveCount());
        assertEquals(seen, notifications);
    }

    @Test
    void deleteDeckRemovesItAndAnUnknownDeckIsRefused() {
        Deck deck = app.createDeck("Java", "");

        app.deleteDeck(deck);

        assertTrue(app.getDecks().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> app.deleteDeck(deck));
        assertThrows(IllegalArgumentException.class, () -> app.addCard(new Deck("Other", ""), "q", "a"));
    }

    @Test
    void aRemovedListenerIsNotNotifiedAnyMore() {
        int[] calls = {0};
        ModelListener listener = () -> calls[0]++;
        app.addListener(listener);
        app.createDeck("One", "");
        app.removeListener(listener);

        app.createDeck("Two", "");

        assertEquals(1, calls[0]);
    }

    @Test
    void aListenerMayRemoveItselfWhileBeingNotified() {
        ModelListener[] self = new ModelListener[1];
        self[0] = () -> app.removeListener(self[0]);
        app.addListener(self[0]);

        app.createDeck("One", ""); // must not throw ConcurrentModificationException
        app.createDeck("Two", "");

        assertEquals(2, notifications);
    }

    @Test
    void listenersAreStillNotifiedWhenSavingFails() {
        DeckRepository failing = new DeckRepository() {
            @Override
            public List<Deck> load() {
                return List.of();
            }

            @Override
            public void save(Collection<Deck> decks) {
                throw new RepositoryException("disk full", null);
            }
        };
        FlashCardApp brokenApp = new FlashCardApp(failing);
        int[] calls = {0};
        brokenApp.addListener(() -> calls[0]++);

        assertThrows(RepositoryException.class, () -> brokenApp.createDeck("Java", ""));

        assertEquals(1, calls[0]);
        assertFalse(brokenApp.getDecks().isEmpty());
    }
}
