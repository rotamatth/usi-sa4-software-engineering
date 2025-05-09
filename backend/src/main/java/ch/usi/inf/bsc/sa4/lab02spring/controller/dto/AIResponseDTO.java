package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;

/**
 * Data Transfer Object (DTO) for AI responses. This class is used to transfer data between
 * different layers of the application, specifically for AI responses.
 *
 * <p>This DTO contains the response from the AI.
 */
public record AIResponseDTO(
    String id,
    String response,
    int likes,
    int dislikes,
    boolean published,
    String fileId,
    String userPrompt,
    String selectedText,
    String attemptId,
    int index) {
  private static String getFileId(AIResponse response) {
    return response instanceof AIFileResponse r ? r.getFileId() : null;
  }

  private static String getUserPrompt(AIResponse response) {
    return response instanceof AIFileResponse r ? r.getUserPrompt() : null;
  }

  private static String getSelectedText(AIResponse response) {
    return response instanceof AIFileResponse r ? r.getSelectedText() : null;
  }

  private static String getAttemptId(AIResponse response) {
    return response instanceof AIAttemptResponse r ? r.getAttemptId() : null;
  }

  private static int getIndex(AIResponse response) {
    return response instanceof AIAttemptResponse r ? r.getIndex() : -1;
  }

  /**
   * Constructor for creating an AIResponseDTO object from an AIResponse object.
   *
   * @param aiResponse The AIResponse object to convert to a DTO.
   */
  public AIResponseDTO(AIResponse aiResponse) {
    this(
        aiResponse.getId(),
        aiResponse.getResponse(),
        aiResponse.getRating().getLikes(),
        aiResponse.getRating().getDislikes(),
        aiResponse.isPublished(),
        getFileId(aiResponse),
        getUserPrompt(aiResponse),
        getSelectedText(aiResponse),
        getAttemptId(aiResponse),
        getIndex(aiResponse));
  }
}
