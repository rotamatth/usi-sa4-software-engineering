package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("In the ShortQuestion class")
class ShortQuestionTests {

  @Test
  @DisplayName("the constructor creates valid objects storing expected values")
  void testConstructor() {
    String text = "Tell us something about the capital of France";
    List<String> requiredKeywords = List.of("Paris", "architecture", "culture");

    ShortQuestion question = new ShortQuestion(text, String.join(",", requiredKeywords));

    assertEquals(text, question.getText());
    assertEquals(String.join(",", requiredKeywords), question.getCorrectAnswerValue());
    assertEquals(QuestionType.SHORT_ANSWER, question.getQuestionType());
  }

  @Test
  @DisplayName("the checkAnswer method returns true even for non-matching numeric answer")
  void testCheckAnswerAlwaysTrue() {
    List<String> requiredKeywords = List.of("Paris", "architecture", "culture");
    ShortQuestion question =
        new ShortQuestion(
            "Tell us something about the capital of France", String.join(",", requiredKeywords));

    // Use a purely numeric string with symbols, guaranteed no keyword match
    ShortAnswer unrelatedAnswer = new ShortAnswer("1234567890 @#!$", Locale.US);

    assertTrue(question.checkAnswer(unrelatedAnswer));
  }
}
