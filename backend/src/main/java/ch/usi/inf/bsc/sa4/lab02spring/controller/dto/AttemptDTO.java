package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import java.util.List;

/**
 * DTO representing an attempt made by a user to solve an exercise.
 *
 * @param attemptid Unique identifier of the attempt
 * @param userid ID of the user who made the attempt
 * @param exerciseid ID of the exercise being attempted
 * @param answers List of answers submitted in this attempt
 * @param successful Indicates whether the attempt was successful
 * @param feedback Feedback provided after the attempt
 * @param checkedAnswers List indicating which answers were correct
 * @param aiFeedback AI Feedback provided after the attempt
 */
public record AttemptDTO(
    String attemptid,
    String userid,
    String exerciseid,
    List<AnswerDTO> answers,
    boolean successful,
    String feedback,
    List<Boolean> checkedAnswers,
    AIFeedbackDTO aiFeedback) {
  /**
   * Constructs AttemptDTO based on an Attempt entity.
   *
   * @param attempt the attempt entity to convert into a DTO
   */
  public AttemptDTO(Attempt attempt) {
    this(
        attempt.getAttemptid(),
        attempt.getUserid(),
        attempt.getExerciseid(),
        attempt.getAnswersDTOs(),
        attempt.isSuccessful(),
        attempt.getFeedback(),
        attempt.getCheckedAnswers(),
        getAIFeedback(attempt));
  }

  private static AIFeedbackDTO getAIFeedback(Attempt attempt) {
    if (attempt.getAiFeedback() != null) {
      return new AIFeedbackDTO(attempt.getAiFeedback());
    }
    return null;
  }
}
