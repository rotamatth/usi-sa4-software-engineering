package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;

/**
 * Data Transfer Object (DTO) for AI responses. This class is used to transfer data between
 * different layers of the application, specifically for AI responses.
 *
 * <p>This DTO contains the response from the AI.
 */
public record AIResponseDTO(String response) {
  /**
   * Constructor for creating an AIResponseDTO object from an AIResponse object.
   *
   * @param aiResponse The AIResponse object to convert to a DTO.
   */
  public AIResponseDTO(AIResponse aiResponse) {
    this(aiResponse.getResponse());
  }
}
