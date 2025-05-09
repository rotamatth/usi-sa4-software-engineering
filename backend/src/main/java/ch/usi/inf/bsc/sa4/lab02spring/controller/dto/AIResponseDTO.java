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
        aiResponse instanceof AIFileResponse aifileresponse ? aifileresponse.getFileId() : null,
        aiResponse instanceof AIFileResponse aifileresponse ? aifileresponse.getUserPrompt() : null,
        aiResponse instanceof AIFileResponse aifileresponse
            ? aifileresponse.getSelectedText()
            : null,
        aiResponse instanceof AIAttemptResponse aiattemptresponse
            ? aiattemptresponse.getAttemptId()
            : null,
        aiResponse instanceof AIAttemptResponse aiattemptresponse
            ? aiattemptresponse.getIndex()
            : -1);
  }
}
