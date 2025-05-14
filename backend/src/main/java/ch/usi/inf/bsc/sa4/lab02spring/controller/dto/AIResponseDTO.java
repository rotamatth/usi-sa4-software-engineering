package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.utils.VoteType;

import java.util.HashMap;
import java.util.Map;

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
    Map<String, VoteType> voters,
    boolean published,
    String fileId,
    String userPrompt,
    String selectedText,
    String attemptId,
    int index,
    String ownerUserId,
    String comment) {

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
        new HashMap<>(aiResponse.getRating().getVoters()),
        aiResponse.isPublished(),
        getFileId(aiResponse),
        getUserPrompt(aiResponse),
        getSelectedText(aiResponse),
        getAttemptId(aiResponse),
        getIndex(aiResponse),
        getOwnerUserId(aiResponse),
        getComment(aiResponse));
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

  private static String getOwnerUserId(AIResponse response) {
    if (response instanceof AIFileResponse r) {
      return r.getOwnerUserId();
    }
    return null;
  }

  private static String getComment(AIResponse response) {
    if (response instanceof AIAttemptResponse r) {
      return r.getComment();
    }
    return null;
  }
}
