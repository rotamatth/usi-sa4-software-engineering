package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Represents a multiple choice answer where the selected option indices are stored in a Set. */
public record MultipleChoiceAnswer(Set<Integer> value)
    implements Answer<Set<Integer>, List<Integer>> {
  /**
   * Constructs a MultipleChoiceAnswer from a list of selected option indices.
   *
   * @param value a list of selected option indices
   */
  public MultipleChoiceAnswer(List<Integer> value) {
    this(new HashSet<>(value));
  }

  /**
   * Returns the type of question this answer corresponds to.
   *
   * @return QuestionType.MULTIPLE_CHOICE
   */
  public QuestionType getQuestionType() {
    return QuestionType.MULTIPLE_CHOICE;
  }

  /**
   * Converts this answer into an AnswerDTO for data transfer.
   *
   * @return the corresponding AnswerDTO
   */
  public AnswerDTO<List<Integer>> getAnswerDTO() {
    return new AnswerDTO<>(new ArrayList<>(this.value), QuestionType.MULTIPLE_CHOICE);
  }
}
