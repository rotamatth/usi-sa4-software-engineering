package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents an attempt by a user to complete an exercise. Stores answers, feedback, and evaluation
 * status.
 */
@Document(collection = "attempts")
public class Attempt {
  /** Unique identifier for the attempt. */
  @Id private String attemptid;

  /** ID of the user who made the attempt. */
  private final String userid;

  /** ID of the exercise being attempted. */
  private final String exerciseid;

  /** List of answers submitted by the user. */
  private final List<Answer> answers;

  /** List of indices of variants that have been answered. */
  private final List<Integer> variantsAnswered;

  /** Feedback provided for the attempt. */
  private String feedback;

  /** List of booleans indicating whether each answer is correct. */
  private List<CheckedAnswer> checkedAnswers;

  /** Indicates whether the attempt was successful. */
  private boolean successful;

  /**
   * For each answer, there are optionally AI responses to it. This is the set of all AI responses
   * to this attempt.
   */
  @DBRef private final List<AIAttemptResponse> aiResponses;

  /**
   * Constructor used by MongoDB when loading persisted attempts (searching an attempt).
   *
   * @param attemptid unique identifier of the attempt
   * @param userid ID of the user who made the attempt
   * @param exerciseid ID of the exercise
   * @param answers list of answers submitted
   * @param variantsAnswered list of indices of variants that have been answered
   * @param successful whether the attempt was successful
   * @param feedback feedback provided for the attempt
   * @param checkedAnswers list of booleans indicating correct answers
   * @param aiResponses AI feedback for wrong answers
   */
  @PersistenceConstructor
  public Attempt(
      String attemptid,
      String userid,
      String exerciseid,
      List<Answer> answers,
      List<Integer> variantsAnswered,
      boolean successful,
      String feedback,
      List<CheckedAnswer> checkedAnswers,
      List<AIAttemptResponse> aiResponses) {
    this.attemptid = attemptid;
    this.userid = userid;
    this.exerciseid = exerciseid;
    this.answers = new ArrayList<>(answers);
    this.variantsAnswered = new ArrayList<>(variantsAnswered);
    this.feedback = feedback;
    this.successful = successful;
    this.checkedAnswers = new ArrayList<>(checkedAnswers);
    this.aiResponses = new ArrayList<>(aiResponses);
  }

  /**
   * Constructor to create a new attempt from a list of AnswerDTOs. Initializes feedback as empty
   * and sets successful to false. There are no AI responses at this point.
   *
   * @param userid ID of the user
   * @param exerciseid ID of the exercise
   * @param answers list of answers submitted as DTOs
   * @param variantsAnswered list of indices of variants that have been answered
   */
  public Attempt(
      String userid, String exerciseid, List<AnswerDTO> answers, List<Integer> variantsAnswered) {
    this.userid = userid;
    this.exerciseid = exerciseid;
    this.answers = new ArrayList<>();
    for (final AnswerDTO answerDTO : answers) {
      this.answers.add(AnswerFactory.createAnswer(answerDTO));
    }
    this.variantsAnswered = new ArrayList<>(variantsAnswered);
    this.feedback = "";
    this.successful = false;
    this.checkedAnswers = new ArrayList<>();
    this.aiResponses = new ArrayList<>();
  }

  public String getAttemptid() {
    return attemptid;
  }

  public String getUserid() {
    return this.userid;
  }

  public String getExerciseid() {
    return exerciseid;
  }

  public List<Answer> getAnswers() {
    return new ArrayList<>(answers);
  }

  public List<Integer> getVariantsAnswered() {
    return new ArrayList<>(variantsAnswered);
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

  public List<CheckedAnswer> getCheckedAnswers() {
    return new ArrayList<>(checkedAnswers);
  }

  public void setCheckedAnswers(List<CheckedAnswer> checkedAnswers) {
    this.checkedAnswers = new ArrayList<>(checkedAnswers);
  }

  /**
   * Sets the checked answer at the specified index to the given value.
   *
   * @param index the index of the answer to set
   * @param checked the value to set
   * @throws IllegalArgumentException if the index is negative or if the answer is not a short
   *     answer
   */
  public void setCheckedAnswer(int index, boolean checked) {
    if (checkedAnswers == null) {
      checkedAnswers = new ArrayList<>();
    }

    if (index < 0) {
      throw new IllegalArgumentException("Index cannot be negative: " + index);
    }

    if (!(answers.get(index) instanceof ShortAnswer)) {
      throw new IllegalArgumentException("Answer at index " + index + " is not a short answer");
    }

    this.checkedAnswers.get(index).setCorrect(checked);
  }

  public List<AIAttemptResponse> getAiResponses() {
    return new ArrayList<>(aiResponses);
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

  /**
   * Sets the unique identifier for this attempt.
   *
   * @param attemptId the unique identifier to set
   */
  public void setAttemptId(String attemptId) {
    this.attemptid = attemptId;
  }

  /**
   * Add an AI response to the attempt.
   *
   * @param aiResponse the AI response to add
   */
  public void addAIResponse(AIAttemptResponse aiResponse) {
    aiResponses.add(aiResponse);
  }
}
