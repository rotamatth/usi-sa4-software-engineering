package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;

/**
 * Data Transfer Object (DTO) for AI responses. This class is used to transfer data between the
 * server and the client.
 *
 * @param id The unique identifier for the AI response.
 * @param response The actual response text from the AI.
 * @param likes The number of likes for the response.
 * @param dislikes The number of dislikes for the response.
 * @param published Indicates whether the response is published or not.
 * @param fileId The ID of the file associated with the response.
 * @param userPrompt The original question or prompt provided by the user.
 * @param selectedText The portion of the text file that was selected by the user.
 * @param attemptId The ID of the attempt associated with the response.
 * @param index The index of the response in the list of responses.
 * @param ownerUserId The ID of the user who owns the response.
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
    int index,
    String ownerUserId) {

  /**
   * Constructor for creating an AIResponseDTO from an AIResponse object.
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
        getIndex(aiResponse),
        getOwnerUserId(aiResponse));
  }

  private static String getFileId(AIResponse response) {
    if (response instanceof AIFileResponse r) {
      return r.getFileId();
    }
    return null;
  }

  private static String getUserPrompt(AIResponse response) {
    if (response instanceof AIFileResponse r) {
      return r.getUserPrompt();
    }
    return null;
  }

  private static String getSelectedText(AIResponse response) {
    if (response instanceof AIFileResponse r) {
      return r.getSelectedText();
    }
    return null;
  }

  private static String getAttemptId(AIResponse response) {
    if (response instanceof AIAttemptResponse r) {
      return r.getAttemptId();
    }
    return null;
  }

  private static int getIndex(AIResponse response) {
    if (response instanceof AIAttemptResponse r) {
      return r.getIndex();
    }
    return -1;
  }

  public static AIResponseDTO fromEntity(AIResponse response) {
    return new AIResponseDTO(
            response.getId(), response.getOwnerUserId(), response.getResponse(), response.isPublished()
    );
  }

  private static String getOwnerUserId(AIResponse response) {
    if (response instanceof AIFileResponse r) {
      return r.getOwnerUserId();
    }
    return null;
  }


}
