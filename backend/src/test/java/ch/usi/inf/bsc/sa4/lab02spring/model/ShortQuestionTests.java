package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("In the ShortQuestion class")
class ShortQuestionTests {

  @Test
  @DisplayName("the constructor creates valid objects storing expected values")
  void testConstructor() {
    String text = "Tell us something about the capital of France";
    Set<String> requiredKeywords = Set.of("Paris", "architecture", "culture");

    ShortQuestion question = new ShortQuestion(text, requiredKeywords);

    assertEquals(text, question.getText());
    assertEquals(Set.of("paris", "architecture", "culture"), question.getCorrectAnswerValue());
    assertEquals(QuestionType.SHORT_ANSWER, question.getQuestionType());
  }

  @Test
  @DisplayName("the checkAnswer method returns false for incorrect answers")
  void testCheckAnswerIncorrect() {
    ShortQuestion question =
        new ShortQuestion(
            "Tell us something about the capital of France",
            Set.of("Paris", "architecture", "culture"));
    ShortAnswer incorrectAnswer = new ShortAnswer("Berlin is the capital of Germany.", Locale.US);

    boolean result = question.checkAnswer(incorrectAnswer);

    assertFalse(result);
  }

  @Test
  @DisplayName("checkAnswer returns false when some keywords are missing")
  void testCheckAnswerCorrect() {
    ShortQuestion question =
        new ShortQuestion("Describe Paris", Set.of("Paris", "culture", "architecture"));
    ShortAnswer answer = new ShortAnswer("Paris is known for its culture.", Locale.US);

    assertFalse(question.checkAnswer(answer));
  }

  @Test
  @DisplayName(
      "checkAnswer returns false when not all required keywords are present, even with noise words")
  void testCheckAnswerWithNoiseWords() {
    ShortQuestion question = new ShortQuestion("Describe Paris", Set.of("Paris", "culture"));
    ShortAnswer answer = new ShortAnswer("Amazing place!", Locale.US);

    assertFalse(question.checkAnswer(answer));
  }
}
