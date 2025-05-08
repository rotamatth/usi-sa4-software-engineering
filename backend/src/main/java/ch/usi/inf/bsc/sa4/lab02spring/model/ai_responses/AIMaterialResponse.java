package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import org.springframework.data.annotation.PersistenceCreator;

/**
 * Represents an AI-generated response associated with a specific material. This class extends
 * {@code AbstractAIResponse} and adds fields for the material ID and the user's original prompt.
 */
public class AIMaterialResponse extends AbstractAIResponse {
  /** MaterialId of the material that the response was given in */
  private String materialId;

  /** The original question or prompt provided by the user that generated this AI response */
  private String userPrompt;

  /**
   * Stores a specific portion of the AI-generated response that has been selected. This field may
   * be used to highlight or indicate a relevant part of the response that aligns with the user's
   * interaction or query.
   */
  private String selectedText;

  @PersistenceCreator
  public AIMaterialResponse(
      String id,
      String response,
      Rating rating,
      Boolean published,
      String materialId,
      String userPrompt) {
    super(id, response, rating, published);
    this.materialId = materialId;
    this.userPrompt = userPrompt;
  }

  /**
   * Constructor for AIMaterialResponse. New AIMaterialResponse objects are created with rating of
   * zero likes and zero dislikes and published status as false.
   *
   * @param response The AI-generated response text
   * @param materialId The ID of the associated material
   * @param question The user's original question
   */
  public AIMaterialResponse(String response, String materialId, String question) {
    super(response);
    this.materialId = materialId;
    this.userPrompt = question;
  }
}
