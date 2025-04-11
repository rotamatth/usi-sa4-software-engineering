package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "attempts")
public class Attempt {
  @Id private String attemptid;
  private String userid;
  private String exerciseid;
  private List<Answer> answers;
  private String feedback;
  private List<Boolean> checkedAnswers;
  private boolean successful;

  // Search an attempt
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

  // Create a new attempt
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

  public boolean getSuccessful() {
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
   * @return the answers in the attempt as a list of AnswerDTOs
   */
  public List<AnswerDTO> getAnswersDTOs() {
    return answers.stream().map(Answer::getAnswerDTO).toList();
  }
}
