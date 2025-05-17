package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.PersistenceCreator;

/**
 * Represents an AI-generated response associated with a specific material. This class extends
 * {@code AbstractAIResponse} and adds fields for the material ID and the user's original prompt.
 */
public class AIFileResponse extends AIResponse {

  /** MaterialId of the material that the response was given in */
  private final String fileId;

  /** The original question or prompt provided by the user that generated this AI response */
  private final String userPrompt;

  /**
   * Stores a specific portion of the AI-generated response that has been selected. This field may
   * be used to highlight or indicate a relevant part of the response that aligns with the user's
   * interaction or query.
   */
  private final String selectedText;

  /** UserId of the user that asked the prompt */
  private final String ownerUserId;

  /**
   * Constructor for AIFileResponse. Used to Spring Boot to create an object from the database.
   *
   * @param id The unique identifier for the response
   * @param response The AI-generated response text
   * @param rating The rating of the response (likes/dislikes)
   * @param published The published status of the response
   * @param fileId The ID of the associated material
   * @param userPrompt The user's original question
   * @param selectedText The portion of the text file that was selected by the user
   */
  @PersistenceCreator
  public AIFileResponse(
      String id,
      String response,
      Rating rating,
      Boolean published,
      String fileId,
      String userPrompt,
      String selectedText,
      List<String> comments,
      String ownerUserId) {
    super(id, response, rating, published, comments == null ? new ArrayList<>() : comments);
    this.fileId = fileId;
    this.userPrompt = userPrompt;
    this.selectedText = selectedText;
    this.ownerUserId = ownerUserId;
  }

  /**
   * Constructor for AIMaterialResponse. New AIMaterialResponse objects are created with rating of
   * zero likes and zero dislikes and published status as false.
   *
   * @param response The AI-generated response text
   * @param fileId The ID of the associated material
   * @param question The user's original question
   * @param selectedText The portion of the text file that was selected by the user
   */
  public AIFileResponse(
      String response, String fileId, String question, String selectedText, String ownerUserId) {
    super(response);
    this.fileId = fileId;
    this.userPrompt = question;
    this.selectedText = selectedText;
    this.ownerUserId = ownerUserId;
  }

  /** Returns the ID of the file associated with this AI response. */
  public String getFileId() {
    return fileId;
  }

  /**
   * Returns the original question or prompt provided by the user that generated this AI response.
   */
  public String getUserPrompt() {
    return userPrompt;
  }

  /** Returns the selected text portion of the file that generated this AI response. */
  public String getSelectedText() {
    return selectedText;
  }

  /** Returns the user ID of the User that asked the prompt. */
  public String getOwnerUserId() {
    return ownerUserId;
  }
}
