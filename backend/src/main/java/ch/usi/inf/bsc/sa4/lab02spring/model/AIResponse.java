package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.Pair;

/**
 * Represents a response from an AI system.
 *
 * @param response The text of the AI's response.
 * @param rating A pair representing the rating of the response.
 */
public record AIResponse(String response, Pair rating, boolean published) {
  public AIResponse(String response, Pair rating) {
    this(response, rating, false);
  }
}
