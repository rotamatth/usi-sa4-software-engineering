package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.Rating;

public record AIFileResponseDTO(
    String response,
    String userPrompt,
    String selectedText,
    String fileId,
    Rating rating,
    Boolean published) {
  public AIFileResponseDTO(AIFileResponse AIFileResponse) {
    this(
        AIFileResponse.getResponse(),
        AIFileResponse.getUserPrompt(),
        AIFileResponse.getSelectedText(),
        AIFileResponse.getFileId(),
        AIFileResponse.getRating(),
        AIFileResponse.getPublished());
  }
}
