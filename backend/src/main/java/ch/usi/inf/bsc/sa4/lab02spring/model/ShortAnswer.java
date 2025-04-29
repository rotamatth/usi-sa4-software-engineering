package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Represents a short answer submitted by a user. The answer stores both the original text and a
 * normalized set of keywords for comparison.
 */
public record ShortAnswer(Set<String> value, String originalText, Locale locale)
    implements Answer<Set<String>, String> {

  /** Word split pattern for spaces */
  private static final Pattern WORD_SPLIT_PATTERN =
      Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

  /** Pattern for symbols to be removed */
  private static final Pattern SYMBOLS_PATTERN = Pattern.compile("[,.;!?]");

  /**
   * Constructs a ShortAnswer by extracting a set of lowercase words from the original text.
   *
   * @param originalText the full response submitted by the user
   */
  public ShortAnswer(String originalText, Locale locale) {
    this(
        new HashSet<>(
            Arrays.asList(
                WORD_SPLIT_PATTERN.split(
                    SYMBOLS_PATTERN.matcher(originalText).replaceAll("").toLowerCase(locale)))),
        originalText,
        locale);
  }

  /**
   * Returns the type of this answer.
   *
   * @return QuestionType.SHORT_ANSWER
   */
  public QuestionType getQuestionType() {
    return QuestionType.SHORT_ANSWER;
  }

  /**
   * Converts this short answer into an AnswerDTO.
   *
   * @return the corresponding AnswerDTO with the original text
   */
  public AnswerDTO<String> getAnswerDTO() {
    return new AnswerDTO<>(originalText, QuestionType.SHORT_ANSWER);
  }
}
