package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.data.annotation.PersistenceConstructor;

/**
 * Represents a short answer question where correctness is based on the presence of required
 * keywords.
 */
public class ShortQuestion extends AbstractQuestion<Set<String>, String> {
  /** Pattern to match punctuation characters in the answer */
  private static final Pattern PUNCTUATION_PATTERN = Pattern.compile("[,.;!?]");

  /**
   * Constructs a new ShortQuestion with the given text and required keywords. All keywords are
   * normalized to lowercase for consistent comparison.
   *
   * @param text the question text or prompt
   * @param correctAnswerValue the set of required keywords to be matched in a correct answer
   */
  @PersistenceConstructor
  public ShortQuestion(String text, Set<String> correctAnswerValue) {
    super(
        text,
        correctAnswerValue.stream().map(String::toLowerCase).collect(Collectors.toSet()),
        QuestionType.SHORT_ANSWER);
  }

  private static Set<String> normalizeAns(Set<String> answer) {
    final Set<String> prepositions =
        Set.of("a", "an", "the", "is", "are", "of", "to", "in", "on", "for", "by");
    return answer.stream()
        .map(word -> PUNCTUATION_PATTERN.matcher(word).replaceAll("").toLowerCase(Locale.US))
        .filter(word -> !word.isEmpty() && !prepositions.contains(word))
        .collect(Collectors.toSet());
  }

  /**
   * Checks if the student's answer contains all required keywords.
   *
   * @param studentAnswer the student's submitted answer
   * @return true if all required keywords are present, false otherwise
   */
  @Override
  public boolean checkAnswer(Answer<Set<String>, String> studentAnswer) {

    final Set<String> normalizedAnswer = studentAnswer.value();
    final Set<String> normalizedCorrectAnswer = normalizeAns(getCorrectAnswerValue());

    return normalizedAnswer.containsAll(normalizedCorrectAnswer);
  }
}
