package ch.usi.inf.bsc.sa4.lab02spring.model;

import static ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType.MULTIPLE_CHOICE;
import static ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType.SHORT_ANSWER;
import static ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType.TRUE_FALSE;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import java.util.List;
import java.util.Locale;

/**
 * Factory class for creating {@link Answer} objects based on the provided {@link AnswerDTO}. This
 * encapsulates the logic for translating data-transfer representations into domain-specific answer
 * implementations depending on question type.
 */
public class AnswerFactory {

  /**
   * Creates an {@link Answer} object based on the provided {@link AnswerDTO}. *
   *
   * @param answerDTO the AnswerDTO to convert
   * @return the corresponding Answer implementation
   * @throws IllegalArgumentException if the question type is unknown
   */
  public static Answer createAnswer(AnswerDTO answerDTO) {
    if (answerDTO.questionType() == TRUE_FALSE) {
      // Cast the frontend value to Boolean and return a TrueFalseAnswer
      return new TrueFalseAnswer((Boolean) answerDTO.frontendValue());
    } else if (answerDTO.questionType() == SHORT_ANSWER) {
      // Cast the frontend value to String and return a ShortAnswer
      return new ShortAnswer((String) answerDTO.frontendValue(), Locale.US);
    } else if (answerDTO.questionType() == MULTIPLE_CHOICE) {
      // Cast the frontend value to List<Integer> and return a MultipleChoiceAnswer
      return new MultipleChoiceAnswer((List<Integer>) answerDTO.frontendValue());
    } else {
      throw new IllegalArgumentException("Unknown answer type: " + answerDTO.questionType());
    }
  }
}
