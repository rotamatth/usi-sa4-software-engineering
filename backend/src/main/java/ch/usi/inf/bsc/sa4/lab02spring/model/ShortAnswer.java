package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a short answer submitted by a user.
 * The answer stores both the original text and a normalized set of keywords for comparison.
 */
public record ShortAnswer(Set<String> value, String originalText) implements Answer<Set<String>> {

  /**
   * Constructs a ShortAnswer by extracting a set of lowercase words from the original text.
   *
   * @param originalText the full response submitted by the user
   */
  public ShortAnswer(String originalText) {
    // sets the value of the answer to the set of unique words found in the original text submitted
    // by user
    this(
        new HashSet<>(
            Arrays.asList(originalText.replaceAll("[.?!,]", "").toLowerCase().split("\\s+"))),
        originalText);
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
  public AnswerDTO getAnswerDTO() {
    return new AnswerDTO<>(originalText, QuestionType.SHORT_ANSWER);
  }
}
