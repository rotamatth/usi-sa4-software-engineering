package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.annotation.PersistenceConstructor;

/** Represents a multiple-choice question with a list of options and one or more correct answers. */
public class MultipleChoiceQuestion extends AbstractQuestion<Set<Integer>, List<Integer>> {

  /** List of answer options for the question */
  private final List<String> options;

  /**
   * Constructor for MultipleChoiceQuestion.
   *
   * @param text the question text
   * @param options the list of options
   * @param correctAnswerValue the set of correct answer values (indices of the correct options)
   * @spec.requires correctAnswerValue contains only valid indices of the option list
   */
  @JsonCreator
  @PersistenceConstructor
  public MultipleChoiceQuestion(
      @JsonProperty("text") String text,
      @JsonProperty("options") List<String> options,
      @JsonProperty("correctAnswerValue") Set<Integer> correctAnswerValue) {
    super(text, correctAnswerValue, QuestionType.MULTIPLE_CHOICE);
    this.options = new ArrayList<>(options);
  }

  /**
   * Returns the list of answer options for the question.
   *
   * @return the list of options
   */
  public List<String> getOptions() {
    return new ArrayList<>(this.options);
  }

  /**
   * Checks whether the provided student answer matches the correct answer.
   *
   * @param studentAnswer the student's submitted answer
   * @return true if the answer matches the correct answer, false otherwise
   */
  @Override
  public boolean checkAnswer(Answer<Set<Integer>, List<Integer>> studentAnswer) {
    return studentAnswer.value().equals(getCorrectAnswerValue());
  }
}
