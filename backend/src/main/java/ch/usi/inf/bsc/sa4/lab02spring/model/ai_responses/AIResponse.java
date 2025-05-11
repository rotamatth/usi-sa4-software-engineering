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
  public AIResponse(
      String id, String response, Rating rating, Boolean published, Set<String> voterIds) {
    this.id = id;
    this.response = response;
    this.rating = rating;
    this.published = published;
    if (voterIds == null) {
      this.voterIds = new HashSet<>();
    } else {
      this.voterIds = new HashSet<>(voterIds);
    }
  }

  /**
   * Constructor for creating an AI response with default values.
   *
   * @param response The actual response text from the AI.
   */
  public AIResponse(String response) {
    this.response = response;
    this.voterIds = new HashSet<>();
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

  public Set<String> getVoterIds() {
    return new HashSet<>(voterIds);
  }

  /**
   * ** Checks if a user has already voted on the response.
   *
   * @param userId The user's ID to check.
   * @return True if the user has already voted, false otherwise.
   */
  public boolean hasAlreadyVoted(String userId) {
    synchronized (voterIds) {
      return voterIds.contains(userId);
    }
  }

  /**
   * Adds a like to the response and returns the updated like count.
   *
   * @param userId The user's ID who liked the response.
   */
  public void like(String userId) {
    synchronized (voterIds) {
      if (voterIds.contains(userId)) {
        return;
      }
      voterIds.add(userId);
      this.rating.addLike();
    }
  }

  /**
   * Adds a dislike to the response and returns the updated dislike count.
   *
   * @param userId The user's ID who disliked the response.
   */
  public void dislike(String userId) {
    synchronized (voterIds) {
      if (!voterIds.add(userId)) {
        throw new IllegalStateException("User '" + userId + "' has already rated this answer.");
      }
      rating.addDislike();
    }
  }
}
