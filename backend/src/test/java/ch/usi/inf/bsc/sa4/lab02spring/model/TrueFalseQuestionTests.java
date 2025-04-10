package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("In the TrueFalseQuestion class")
class TrueFalseQuestionTests {

    @Test
    @DisplayName("the constructor creates valid objects storing expected values")
    void testConstructor() {
        String text = "Is the sky blue?";
        boolean correctAnswerValue = true;

        TrueFalseQuestion question = new TrueFalseQuestion(text, correctAnswerValue);

        assertEquals(text, question.getText());
        assertEquals(correctAnswerValue, question.getCorrectAnswerValue());
        assertEquals(QuestionType.TRUE_FALSE, question.getQuestionType());
    }

    @Test
    @DisplayName("the checkAnswer method returns true for correct answers")
    void testCheckAnswerCorrect() {
        TrueFalseQuestion question = new TrueFalseQuestion("Is the sky blue?", true);
        TrueFalseAnswer correctAnswer = new TrueFalseAnswer(true);

        boolean result = question.checkAnswer(correctAnswer);

        assertEquals(true, result);
    }

    @Test
    @DisplayName("the checkAnswer method returns false for incorrect answers")
    void testCheckAnswerIncorrect() {
        TrueFalseQuestion question = new TrueFalseQuestion("Is the sky blue?", true);
        TrueFalseAnswer incorrectAnswer = new TrueFalseAnswer(false);

        boolean result = question.checkAnswer(incorrectAnswer);

        assertEquals(false, result);
    }

}
