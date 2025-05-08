package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.Pair;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

/** Represents feedback from an AI system, including the attempt ID and a list of AI responses. */
@Document(collection = "ai_feedback")
public class AIFeedback {

  /** Unique identifier for the feedback. */
  @Id private String id;

  /** List of AI responses provided as feedback. */
  private final List<AIResponse> responses;

  /**
   * Constructor used by the persistence framework to restore feedback.
   *
   * @param id unique identifier of the feedback
   * @param responses list of AI responses provided as feedback
   */
  @PersistenceConstructor
  public AIFeedback(String id, List<AIResponse> responses) {
    this.id = id;
    this.responses = new ArrayList<>(responses);
  }

  /**
   * Constructor for creating new feedback (ID is assigned later).
   *
   * @param responses list of AI responses provided as feedback
   */
  public AIFeedback(List<AIResponse> responses) {
    this.responses = new ArrayList<>(responses);
  }

  /**
   * Returns the ID of the feedback.
   *
   * @return the ID of the feedback
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the list of AI responses provided as feedback.
   *
   * @return the list of AI responses
   */
  public List<AIResponse> getResponses() {
    return new ArrayList<>(responses);
  }

  /**
   * Updates the rating of an AI response at a specific index.
   *
   * @param index the index of the response to update
   * @param newLike the new like rating
   * @param newDislike the new dislike rating
   */
  public void updateRatingAtIndex(int index, int newLike, int newDislike) {
    final Pair newRating = new Pair(newLike, newDislike);
    final AIResponse resp = this.responses.get(index);
    this.responses.set(index, new AIResponse(resp.response(), newRating, resp.published()));
  }

  /**
   * Updates the published status of an AI response at a specific index.
   *
   * @param index
   */
  public void togglePublishedAtIndex(int index) {
    final AIResponse resp = this.responses.get(index);
    this.responses.set(index, new AIResponse(resp.response(), resp.rating(), !resp.published()));
  }
}
