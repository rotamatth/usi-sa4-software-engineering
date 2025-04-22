package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents an attempt by a user to complete an exercise. Stores answers, feedback, and evaluation
 * status.
 */
@Document(collection = "attempts")
public class Attempt {
  @Id private String attemptid;
  private final String userid;
  private final String exerciseid;
  private final List<Answer> answers;
  private String feedback;
  private List<Boolean> checkedAnswers;
  private boolean successful;

  /**
   * Constructor used by MongoDB when loading persisted attempts (searching an attempt).
   *
   * @param attemptid unique identifier of the attempt
   * @param userid ID of the user who made the attempt
   * @param exerciseid ID of the exercise
   * @param answers list of answers submitted
   * @param successful whether the attempt was successful
   * @param feedback feedback provided for the attempt
   * @param checkedAnswers list of booleans indicating correct answers
   */
  @PersistenceConstructor
  public Attempt(
      String attemptid,
      String userid,
      String exerciseid,
      List<Answer> answers,
      boolean successful,
      String feedback,
      List<Boolean> checkedAnswers) {
    this.attemptid = attemptid;
    this.userid = userid;
    this.exerciseid = exerciseid;
    this.answers = answers;
    this.feedback = feedback;
    this.successful = successful;
    this.checkedAnswers = checkedAnswers;
  }

  /**
   * Constructor to create a new attempt from a list of AnswerDTOs. Initializes feedback as empty
   * and sets successful to false.
   *
   * @param userid ID of the user
   * @param exerciseid ID of the exercise
   * @param answers list of answers submitted as DTOs
   */
  public Attempt(String userid, String exerciseid, List<AnswerDTO> answers) {
    this.userid = userid;
    this.exerciseid = exerciseid;
    this.answers = new ArrayList<>();
    for (AnswerDTO answerDTO : answers) {
      this.answers.add(AnswerFactory.createAnswer(answerDTO));
    }
    this.feedback = "";
    this.successful = false;
    this.checkedAnswers = new ArrayList<>();
  }

  public String getAttemptid() {
    return attemptid;
  }

  public String getUserid() {
    return userid;
  }

  public String getExerciseid() {
    return exerciseid;
  }

  public List<Answer> getAnswers() {
    return answers;
  }

  public String getFeedback() {
    return feedback;
  }

  public boolean isSuccessful() {
    return successful;
  }

  public void setSuccessful(boolean successful) {
    this.successful = successful;
  }

  public void setFeedback(String feedback) {
    this.feedback = feedback;
  }

  public List<Boolean> getCheckedAnswers() {
    return this.checkedAnswers;
  }

  public void setCheckedAnswers(List<Boolean> checkedAnswers) {
    this.checkedAnswers = checkedAnswers;
  }

  /**
   * @return the number of answers in the attempt
   */
  public int numOfAnswers() {
    return answers.size();
  }

  /**
   * Converts answers in this attempt to a list of AnswerDTOs.
   *
   * @return list of AnswerDTOs
   */
  public List<AnswerDTO> getAnswersDTOs() {
    return answers.stream().map(Answer::getAnswerDTO).toList();
  }
}
