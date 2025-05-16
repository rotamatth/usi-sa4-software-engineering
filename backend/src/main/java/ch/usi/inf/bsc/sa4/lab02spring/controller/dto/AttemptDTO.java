package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.CheckedAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import java.util.Collections;
import java.util.List;

/**
 * DTO representing an attempt made by a user to solve an exercise.
 *
 * @param attemptid Unique identifier of the attempt
 * @param userid ID of the user who made the attempt
 * @param exerciseid ID of the exercise being attempted
 * @param answers List of answers submitted in this attempt
 * @param variantsAnswered indices of the variants answered
 * @param successful Indicates whether the attempt was successful
 * @param feedback Feedback provided after the attempt
 * @param checkedAnswers List indicating which answers were correct
 * @param aiResponses AI responses for the attempt (could be null)
 */
public record AttemptDTO(
    String attemptid,
    String userid,
    String exerciseid,
    List<AnswerDTO> answers,
    List<Integer> variantsAnswered,
    boolean successful,
    String feedback,
    List<CheckedAnswer> checkedAnswers,
    List<AIResponseDTO> aiResponses) {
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
        attempt.getVariantsAnswered(),
        attempt.isSuccessful(),
        attempt.getFeedback(),
        attempt.getCheckedAnswers(),
        getAIResponses(attempt));
  }

  private static List<AIResponseDTO> getAIResponses(Attempt attempt) {
    if (attempt.getAiResponses() != null) {
      return attempt.getAiResponses().stream()
          .map(
              (AIAttemptResponse aiResponse) -> {
                if (aiResponse != null) {
                  return new AIResponseDTO(aiResponse);
                } else {
                  return null;
                }
              })
          .toList();
    }
    return Collections.emptyList();
  }
}
