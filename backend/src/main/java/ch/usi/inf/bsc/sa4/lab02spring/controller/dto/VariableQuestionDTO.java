package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.VariableQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.List;

/**
 * Data Transfer Object for variable questions. It contains a list of variants and the question
 * type.
 */
public record VariableQuestionDTO(
    String commonText, QuestionType questionType, List<AbstractQuestion> variants) {

  /**
   * Constructor for VariableQuestionDTO.
   *
   * @param question the VariableQuestion to be converted to DTO
   */
  public VariableQuestionDTO(VariableQuestion question) {
    this(question.getCommonText(), question.getQuestionType(), question.getAllVariants());
  }
}
