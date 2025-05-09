package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import org.springframework.data.annotation.PersistenceCreator;

/**
 * Represents an AI-generated response associated with a specific material. This class extends
 * {@code AbstractAIResponse} and adds fields for the material ID and the user's original prompt.
 */
public class AIFileResponse extends AIResponse {
  /** MaterialId of the material that the response was given in */
  private String fileId;

  /** The original question or prompt provided by the user that generated this AI response */
  private String userPrompt;

  /**
   * Stores a specific portion of the AI-generated response that has been selected. This field may
   * be used to highlight or indicate a relevant part of the response that aligns with the user's
   * interaction or query.
   */
  private String selectedText;

  @PersistenceCreator
  public AIFileResponse(
      String id,
      String response,
      Rating rating,
      Boolean published,
      String fileId,
      String userPrompt) {
    super(id, response, rating, published);
    this.fileId = fileId;
    this.userPrompt = userPrompt;
  }

  /**
   * Constructor for AIMaterialResponse. New AIMaterialResponse objects are created with rating of
   * zero likes and zero dislikes and published status as false.
   *
   * @param response The AI-generated response text
   * @param fileId The ID of the associated material
   * @param question The user's original question
   */
  public AIFileResponse(String response, String fileId, String question) {
    super(response);
    this.fileId = fileId;
    this.userPrompt = question;
  }
}
