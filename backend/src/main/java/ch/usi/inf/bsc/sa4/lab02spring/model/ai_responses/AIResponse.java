package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import java.util.HashSet;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Class representing an AI response. This class is used as a base for different types of AI
 * responses.
 */
@Document(collection = "ai_responses")
public class AIResponse {

  /** Unique identifier for the AI response. */
  @Id private String id;

  /** The actual response text from the AI. */
  private final String response;

  /** The rating given to the AI response, which can be used to evaluate its quality. */
  private final Rating rating;

  /**
   * A flag indicating whether the response has been published (made public to all users) or not.
   */
  private Boolean published;

  /** Set of user's ID who have voted on the AiResponse. */
  private final Set<String> voterIds;

  /**
   * Constructor used by the persistence framework (e.g., MongoDB).
   *
   * @param id The unique identifier of the AI response.
   * @param response The actual response text from the AI.
   * @param rating The rating given to the AI response.
   * @param published A flag indicating whether the response is published.
   */
  @PersistenceCreator
  public AIResponse(String id, String response, Rating rating, Boolean published) {
    this.id = id;
    this.response = response;
    this.rating = rating;
    this.published = published;
    this.voterIds = new HashSet<>();
  }

  /**
   * Constructor for creating an AI response with default values.
   *
   * @param response The actual response text from the AI.
   */
  public AIResponse(String response, Set<String> voterIds) {
    this.response = response;
    this.voterIds = voterIds;
    this.rating = new Rating();
    this.published = false;
  }

  /** Returns the response string. */
  public String getResponse() {
    return response;
  }

  /** Returns the rating of the response. */
  public Rating getRating() {
    return rating;
  }

  /** Returns the published status of the response. */
  public Boolean isPublished() {
    return published;
  }

  /** Sets the published status of the response. */
  public void setPublished(Boolean published) {
    this.published = published;
  }

  /** Returns the ID of the response. */
  public String getId() {
    return id;
  }

  /** Sets the ID of the response. */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * @return {@code true} if {@code userId} has already liked/disliked.
   */
  public synchronized boolean hasAlreadyVoted(String userId) {
    return voterIds.contains(userId);
  }

  /** Records that {@code userId} has voted. */
  public synchronized void recordVote(String userId) {
    voterIds.add(userId);
  }

  /**
   * Adds a like to the response and returns the updated like count.
   *
   * @param userId The user's ID who liked the response.
   */
  public synchronized void addLike(String userId) {
    if (hasAlreadyVoted(userId)) {
      throw new IllegalStateException("User '" + userId + "' has already rated this answer.");
    }
    recordVote(userId);
    rating.addLike();
  }

  /**
   * Adds a dislike to the response and returns the updated dislike count.
   *
   * @param userId The user's ID who disliked the response.
   */
  public synchronized void addDislike(String userId) {
    if (hasAlreadyVoted(userId)) {
      throw new IllegalStateException("User '" + userId + "' has already rated this answer.");
    }
    recordVote(userId);
    rating.addDislike();
  }
}
