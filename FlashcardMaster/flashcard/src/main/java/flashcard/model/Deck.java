package flashcard.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A named collection of cards (the aggregate root of its cards).
 */
public class Deck {
    public static final int MAX_DESCRIPTION_LENGTH = 100;

    private String name;
    private String description;
    private final List<Card> cards = new ArrayList<>();

    public Deck(String name, String description) {
        this(name, description, Collections.emptyList());
    }

    /** Used when loading a saved deck, so the cards can be given up front. */
    public Deck(String name, String description, Collection<Card> cards) {
        this.name = checkName(name);
        this.description = checkDescription(description);
        for (Card card : cards) {
            this.cards.add(Objects.requireNonNull(card));
        }
    }

    public String getName() {
        return name;
    }

    /** Never null; an empty string means "no description". */
    public String getDescription() {
        return description;
    }

    /** A read-only view of the cards, in order. */
    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public boolean contains(Card card) {
        return cards.contains(card);
    }

    /** @return the trimmed name; never blank */
    static String checkName(String name) {
        return Texts.requireText(name, "Please enter a deck name.");
    }

    /** @return the trimmed description; null becomes "" */
    static String checkDescription(String description) {
        String text = description == null ? "" : description.trim();
        if (text.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException(
                    "The description can have at most " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return text;
    }

    /** Changes name and description together; if either is invalid nothing changes. */
    void update(String newName, String newDescription) {
        String checkedName = checkName(newName);
        String checkedDescription = checkDescription(newDescription);
        this.name = checkedName;
        this.description = checkedDescription;
    }

    void addCard(Card card) {
        cards.add(Objects.requireNonNull(card));
    }

    boolean removeCard(Card card) {
        return cards.remove(card);
    }
}
