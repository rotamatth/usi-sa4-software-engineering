package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

/**
 * Data Transfer Object representing an answer.
 *
 * @param frontendValue the value coming from the frontend (generic type)
 * @param questionType the type of question associated with the answer
 */
public record AnswerDTO<T>(T frontendValue, QuestionType questionType) {
  /**
   * Constructs an AnswerDTO with the given value and question type.
   *
   * @param frontendValue the value coming from the frontend
   * @param questionType the type of the question
   */
  public AnswerDTO(T frontendValue, QuestionType questionType) {
    this.frontendValue = frontendValue;
    this.questionType = questionType;
  }
}
