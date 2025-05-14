package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import org.springframework.data.annotation.PersistenceCreator;

/**
 * Represents an AI-generated response associated with a specific attempt. This class extends {@code
 * AbstractAIResponse} and adds fields for the attempt ID and the index of targeted answer in the
 * attempt.
 */
public class AIAttemptResponse extends AIResponse {

  /** The ID of the attempt associated with this response */
  private final String attemptId;

  /**
   * The index of question (in an exercise) / the index of answer (in an attempt) associated with
   * this response. For example, when index is 0, it means that this response is to the first answer
   * of an attempt to the first question of the corresponding exercise.
   */
  private final int index;

  /**
   * A comment that can be added to clarify or correct aspects of the AI response. This is typically
   * used for public responses that need additional context or correction.
   */
  private String comment;

  /**
   * Constructor for AIAttemptResponse. Used to Spring Boot to create an object from the database.
   *
   * @param id The unique identifier for the response
   * @param response The AI-generated response text
   * @param rating The rating of the response (likes/dislikes)
   * @param published The published status of the response
   * @param attemptId The ID of the associated attempt
   * @param index The index of answer (in an exercise) and the index of answer (in an attempt)
   * @param comment A comment clarifying or correcting aspects of the response
   */
  @PersistenceCreator
  public AIAttemptResponse(
      String id,
      String response,
      Rating rating,
      Boolean published,
      String attemptId,
      int index,
      String comment) {
    super(id, response, rating, published);
    this.attemptId = attemptId;
    this.index = index;
    this.comment = comment;
  }

  /**
   * Constructor for AIAttemptResponse. New AIAttemptResponse objects are created with rating of
   * zero likes and zero dislikes and published status as false.
   *
   * @param response The AI-generated response text
   * @param attemptId The ID of the associated attempt
   * @param index The index of question (in an exercise) / the index of answer (in an attempt)
   */
  public AIAttemptResponse(String response, String attemptId, int index) {
    super(response);
    this.attemptId = attemptId;
    this.index = index;
    this.comment = "";
  }

  /**
   * Gets the ID of the associated attempt.
   *
   * @return The ID of the associated attempt
   */
  public String getAttemptId() {
    return attemptId;
  }

  /**
   * Gets the index of the answer in the attempt.
   *
   * @return The index of the answer in the attempt
   */
  public int getIndex() {
    return index;
  }

  /**
   * Gets the comment associated with this response.
   *
   * @return The comment text, or null if no comment exists
   */
  public String getComment() {
    return comment;
  }

  /**
   * Sets a comment for this response.
   *
   * @param comment The comment text to set
   */
  public void setComment(String comment) {
    this.comment = comment;
  }
}
