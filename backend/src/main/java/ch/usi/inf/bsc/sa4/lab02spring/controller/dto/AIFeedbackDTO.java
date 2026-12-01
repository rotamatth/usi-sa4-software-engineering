package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.AIFeedback;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import java.util.List;

public record AIFeedbackDTO(List<AIResponse> responseList) {
  /**
   * Constructs an AIFeedbackDTO based on an AIFeedback entity.
   *
   * @param aiFeedback the AIFeedback entity to convert into a DTO
   */
  public AIFeedbackDTO(AIFeedback aiFeedback) {
    this(List.copyOf(aiFeedback.getResponses()));
  }
}
