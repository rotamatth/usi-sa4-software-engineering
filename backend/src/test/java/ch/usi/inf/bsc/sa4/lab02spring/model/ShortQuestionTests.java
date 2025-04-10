package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the ShortQuestion class")
class ShortQuestionTests {

    @Test
    @DisplayName("the constructor creates valid objects storing expected values")
    void testConstructor() {
        String text = "Tell us something about the capital of France";
        Set<String> correctAnswerValue = Set.of("Paris", "architecture", "culture");

        ShortQuestion question = new ShortQuestion(text, correctAnswerValue);

        assertEquals(text, question.getText());
        assertEquals(correctAnswerValue, question.getCorrectAnswerValue());
        assertEquals(QuestionType.SHORT_ANSWER, question.getQuestionType());
    }

    @Test
    @DisplayName("the checkAnswer method returns true for correct answers")
    void testCheckAnswerCorrect() {
        ShortQuestion question = new ShortQuestion("Tell us something about the capital of France", Set.of("Paris", "architecture", "culture"));
        ShortAnswer correctAnswer = new ShortAnswer("Paris has beautiful architecture and rich culture.");

        boolean result = question.checkAnswer(correctAnswer);

        assertTrue(result);
    }

    @Test
    @DisplayName("the checkAnswer method returns false for incorrect answers")
    void testCheckAnswerIncorrect() {
        ShortQuestion question = new ShortQuestion("Tell us something about the capital of France", Set.of("Paris", "architecture", "culture"));
        ShortAnswer incorrectAnswer = new ShortAnswer("Berlin is the capital of Germany.");

        boolean result = question.checkAnswer(incorrectAnswer);

        assertFalse(result);
    }

}
