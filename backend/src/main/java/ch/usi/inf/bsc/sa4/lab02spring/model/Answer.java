package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

/**
 * Represents a generic answer to a question.
 *
 * @param <T> the type of the answer's value
 */
public interface Answer<T> {

  /**
   * Returns the actual value of the answer.
   *
   * @return the answer value
   */
  T value();

  /**
   * Returns the type of the question this answer corresponds to.
   *
   * @return the question type
   */
  QuestionType getQuestionType();

  /**
   * Converts this answer into a data transfer object.
   *
   * @return the answer DTO
   */
  AnswerDTO getAnswerDTO();
}
