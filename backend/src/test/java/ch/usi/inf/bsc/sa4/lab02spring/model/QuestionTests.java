package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Question model Tests")
class QuestionTests {

  @Test
  @DisplayName("the constructor creates valid objects storing expected values")
  void testConstructor() {
    String text = "Is the sky blue?";
    boolean correctAnswerValue = true;
    QuestionType questionType = QuestionType.TRUE_FALSE;

    TrueFalseQuestion question = new TrueFalseQuestion(text, correctAnswerValue);

    assertEquals(text, question.getText());
    assertEquals(correctAnswerValue, question.getCorrectAnswerValue());
    assertEquals(questionType, question.getQuestionType());
  }

  @Test
  @DisplayName("the isValidAnswer method returns true for answers with matching question type")
  void testIsValidAnswerMatchingType() {
    TrueFalseQuestion question = new TrueFalseQuestion("Is the sky blue?", true);
    TrueFalseAnswer answer = new TrueFalseAnswer(true);

    assertTrue(question.isValidAnswer(answer));
  }

  @Test
  @DisplayName("the isValidAnswer method returns false for answers with different question type")
  void testIsValidAnswerDifferentType() {
    TrueFalseQuestion question = new TrueFalseQuestion("Is the sky blue?", true);
    ShortAnswer answer = new ShortAnswer("Yes", Locale.US);

    assertFalse(question.isValidAnswer(answer));
  }

  @Test
  @DisplayName("the getText method returns the correct text")
  void testGetText() {
    String text = "What is the capital of France?";
    TrueFalseQuestion question = new TrueFalseQuestion(text, true);

    assertEquals(text, question.getText());
  }

  @Test
  @DisplayName("the getCorrectAnswerValue method returns the correct answer value")
  void testGetCorrectAnswerValue() {
    boolean correctAnswerValue = true;
    TrueFalseQuestion question = new TrueFalseQuestion("Is the sky blue?", correctAnswerValue);

    assertEquals(correctAnswerValue, question.getCorrectAnswerValue());
  }

  @Test
  @DisplayName("the getQuestionType method returns the correct question type")
  void testGetQuestionType() {
    QuestionType questionType = QuestionType.TRUE_FALSE;
    TrueFalseQuestion question = new TrueFalseQuestion("Is the sky blue?", true);

    assertEquals(questionType, question.getQuestionType());
  }
}
