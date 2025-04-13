package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Question;
import java.util.List;
/**
 * DTO for transferring detailed info about an exercise,
 * including:
 *  its questions,
 *  draft status,
 *  and associated topic.
 */
public class ExerciseDTO extends ItemDTO {

  private final List<Question> questions;
  private boolean draft;
  private String topicid;
  /**
   * Constructs an ExerciseDTO from the given Exercise model.
   *
   * @param exercise the Exercise entity to convert into a DTO
   */
  public ExerciseDTO(Exercise exercise) {
    super(exercise);
    this.questions = exercise.getQuestions();
    this.draft = exercise.isDraft();
    this.topicid = exercise.getTopicid();
  }
  /**
   * Returns the list of questions contained in this exercise.
   *
   * @return list of questions
   */
  public List<Question> getQuestions() {
    return questions;
  }
  /**
   * Indicates whether the exercise is in draft state.
   *
   * @return true if the exercise is a draft; false otherwise
   */
  public boolean getDraft() {
    return draft;
  }
  /**
   * Returns the ID of the topic associated with this exercise.
   *
   * @return topic ID
   */
  public String getTopicid() {
    return topicid;
  }
}
