package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import java.util.HashSet;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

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

  @Field("user votes")
  private Set<String> userVotes = new HashSet<>();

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
  }

  /**
   * Constructor for creating an AI response with default values.
   *
   * @param response The actual response text from the AI.
   */
  public AIResponse(String response) {
    this.response = response;
    this.rating = new Rating();
    this.published = false;
  }

  /** Returns the ID of the response. */
  public String getId() {
    return id;
  }

  /** Sets the ID of the response. */
  public void setId(String id) {
    this.id = id;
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
   * @return {@code true} if {@code username} has already liked/disliked.
   */
  public boolean hasAlreadyVoted(String username) {
    return userVotes.contains(username);
  }

  /** Records that {@code username} has voted. */
  public void recordVote(String username) {
    userVotes.add(username);
  }

  /** Returns the set of users who have voted. */
  public int addLike(String username) {
    if (hasAlreadyVoted(username)) {
      throw new IllegalStateException("User '" + username + "' has already rated this answer.");
    }
    recordVote(username);
    return rating.addLike();
  }

  public int addDislike(String username) {
    if (hasAlreadyVoted(username)) {
      throw new IllegalStateException("User '" + username + "' has already rated this answer.");
    }
    recordVote(username);
    return rating.addDislike();
  }

  /** Increments the number of likes by one. */
  public int addLike() {
    return this.rating.addLike();
  }

  /** Increments the number of dislikes by one. */
  public int addDislike() {
    return this.rating.addDislike();
  }

  /*like and dislike duplicate vote helper */

}
