package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AbstractAIResponse;

public record AIResponseDTO(String response) {
  public AIResponseDTO(AbstractAIResponse aiResponse) {
    this(aiResponse.getResponse());
  }
}
