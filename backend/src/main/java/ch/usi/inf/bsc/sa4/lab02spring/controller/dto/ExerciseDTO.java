package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for transferring detailed info about an exercise, including: its questions, draft status, and
 * associated topic.
 */
public class ExerciseDTO extends ItemDTO {

  /** The questions contained in this exercise. */
  private final List<VariableQuestionDTO> questions;

  /** Indicates whether the exercise is in draft state. */
  private boolean draft;

  /** The ID of the topic associated with this exercise. */
  private final String topicid;

  /** The start time of the exercise (can be null). */
  private final LocalDateTime startTime;

  /** The end time of the exercise (can be null). */
  private final LocalDateTime endTime;

  /** Indicates whether the exercise is available for solving now. */
  private final boolean availableNow;

  /**
   * Constructs an ExerciseDTO from the given Exercise model.
   *
   * @param exercise the Exercise entity to convert into a DTO
   */
  public ExerciseDTO(Exercise exercise) {
    super(exercise);
    this.questions = exercise.getQuestions().stream().map(VariableQuestionDTO::new).toList();
    this.draft = exercise.isDraft();
    this.topicid = exercise.getTopicid();
    this.startTime = exercise.getStartTime().orElse(null);
    this.endTime = exercise.getEndTime().orElse(null);
    this.availableNow = exercise.isAvailable(LocalDateTime.now());
  }

  /**
   * Returns the list of questions contained in this exercise.
   *
   * @return list of questions
   */
  public List<VariableQuestionDTO> getQuestions() {
    return new ArrayList<>(questions);
  }

  /**
   * Indicates whether the exercise is in draft state.
   *
   * @return true if the exercise is a draft; false otherwise
   */
  public boolean isDraft() {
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

  /**
   * Returns the start time of the exercise.
   *
   * @return start time, or null if not set
   */
  public LocalDateTime getStartTime() {
    return startTime;
  }

  /**
   * Returns the end time of the exercise.
   *
   * @return end time, or null if not set
   */
  public LocalDateTime getEndTime() {
    return endTime;
  }

  /**
   * Indicates whether the exercise is available for solving now.
   *
   * @return true if the exercise is available; false otherwise
   */
  public boolean isAvailableNow() {
    return availableNow;
  }
}
