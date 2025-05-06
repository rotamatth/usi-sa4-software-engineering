package ch.usi.inf.bsc.sa4.lab02spring.model;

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
  private final List<AIResponse> response;

  /**
   * Constructor used by the persistence framework to restore feedback.
   *
   * @param id unique identifier of the feedback
   * @param response list of AI responses provided as feedback
   */
  @PersistenceConstructor
  public AIFeedback(String id, List<AIResponse> response) {
    this.id = id;
    this.response = response;
  }

  /**
   * Constructor for creating new feedback (ID is assigned later).
   *
   * @param response list of AI responses provided as feedback
   */
  public AIFeedback(List<AIResponse> response) {
    this.response = response;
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
    return response;
  }
}
