package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the MultipleChoiceQuestion class")
class MultipleChoiceQuestionTests {

    @Test
    @DisplayName("the constructor creates valid objects storing expected values")
    void testConstructor() {
        String text = "What is the capital of France?";
        List<String> options = List.of("Berlin", "Madrid", "Paris", "Rome");
        Set<Integer> correctAnswerValue = Set.of(2);

        MultipleChoiceQuestion question = new MultipleChoiceQuestion(text, options, correctAnswerValue);

        assertEquals(text, question.getText());
        assertEquals(options, question.getOptions());
        assertEquals(correctAnswerValue, question.getCorrectAnswerValue());
    }

    @Test
    @DisplayName("the checkAnswer method returns true for correct answers")
    void testCheckAnswerCorrect() {
        String text = "What is the capital of France?";
        List<String> options = List.of("Berlin", "Madrid", "Paris", "Rome");
        Set<Integer> correctAnswerValue = Set.of(2);

        MultipleChoiceQuestion question = new MultipleChoiceQuestion(text, options, correctAnswerValue);
        MultipleChoiceAnswer correctAnswer = new MultipleChoiceAnswer(Set.of(2));

        assertTrue(question.checkAnswer(correctAnswer));
    }

    @Test
    @DisplayName("the checkAnswer method returns false for incorrect answers")
    void testCheckAnswerIncorrect() {
        String text = "What is the capital of France?";
        List<String> options = List.of("Berlin", "Madrid", "Paris", "Rome");
        Set<Integer> correctAnswerValue = Set.of(2);

        MultipleChoiceQuestion question = new MultipleChoiceQuestion(text, options, correctAnswerValue);
        MultipleChoiceAnswer incorrectAnswer = new MultipleChoiceAnswer(Set.of(1));

        assertFalse(question.checkAnswer(incorrectAnswer));
    }


}
