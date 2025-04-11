package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import java.util.List;

public record AttemptDTO(
    String Attemptid,
    String userid,
    String exerciseid,
    List<AnswerDTO> answers,
    boolean successful,
    String feedback,
    List<Boolean> checkedAnswers) {

  public AttemptDTO(Attempt attempt) {
    this(
        attempt.getAttemptid(),
        attempt.getUserid(),
        attempt.getExerciseid(),
        attempt.getAnswersDTOs(),
        attempt.getSuccessful(),
        attempt.getFeedback(),
        attempt.getCheckedAnswers());
  }
}
