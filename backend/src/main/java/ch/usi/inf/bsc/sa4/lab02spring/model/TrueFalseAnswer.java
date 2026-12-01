package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

/** Represents a true/false type answer submitted by a user. */
public record TrueFalseAnswer(Boolean value) implements Answer<Boolean, Boolean> {

  /**
   * Returns the question type this answer corresponds to.
   *
   * @return QuestionType.TRUE_FALSE
   */
  public QuestionType getQuestionType() {
    return QuestionType.TRUE_FALSE;
  }

  /**
   * Converts this answer into an AnswerDTO for data transfer.
   *
   * @return the corresponding AnswerDTO
   */
  public AnswerDTO<Boolean> getAnswerDTO() {
    return new AnswerDTO<>(this.value, QuestionType.TRUE_FALSE);
  }
}
