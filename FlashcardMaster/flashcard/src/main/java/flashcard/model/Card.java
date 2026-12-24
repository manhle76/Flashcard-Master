package flashcard.model;

/**
 * One flashcard: a question (front) and an answer (back).
 *
 * A Card is an entity: two cards with the same text are still two
 * different cards, so equals/hashCode are intentionally NOT overridden. The deck
 * can therefore remove exactly the card the user selected, even if another card
 * has identical text.
 *
 * The card validates itself: it can never exist with an
 * empty question or answer.
 */
public class Card {
    private static final String EMPTY_QUESTION = "The question cannot be empty.";
    private static final String EMPTY_ANSWER = "The answer cannot be empty.";

    private String question;
    private String answer;

    public Card(String question, String answer) {
        this.question = Texts.requireText(question, EMPTY_QUESTION);
        this.answer = Texts.requireText(answer, EMPTY_ANSWER);
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    /** Changes both sides together. If either is invalid the card stays unchanged. */
    public void edit(String newQuestion, String newAnswer) {
        String checkedQuestion = Texts.requireText(newQuestion, EMPTY_QUESTION);
        String checkedAnswer = Texts.requireText(newAnswer, EMPTY_ANSWER);
        this.question = checkedQuestion;
        this.answer = checkedAnswer;
    }
}
