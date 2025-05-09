package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.Rating;

/**
 * Data Transfer Object (DTO) for AI file responses. This class is used to transfer data between
 * different layers of the application, specifically for AI file responses.
 *
 * <p>This DTO contains the response from the AI, the user's prompt, the selected text, the file ID,
 * the rating given to the response, and a flag indicating whether the response has been published.
 */
public record AIFileResponseDTO(
    String response,
    String userPrompt,
    String selectedText,
    String fileId,
    Rating rating,
    Boolean published) {
  /**
   * Constructor for creating an AIFileResponseDTO object from an AIFileResponse object.
   *
   * @param aiFileResponse
   */
  public AIFileResponseDTO(AIFileResponse aiFileResponse) {
    this(
        aiFileResponse.getResponse(),
        aiFileResponse.getUserPrompt(),
        aiFileResponse.getSelectedText(),
        aiFileResponse.getFileId(),
        aiFileResponse.getRating(),
        aiFileResponse.isPublished());
  }
}
