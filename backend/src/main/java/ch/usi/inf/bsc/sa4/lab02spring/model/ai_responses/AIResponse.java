package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import java.util.ArrayList;
import java.util.List;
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

  /** A list of comments associated with the AI response. */
  private final List<String> comments;

  /**
   * A flag indicating whether the response has been published (made public to all users) or not.
   */
  private Boolean published;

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
      String id, String response, Rating rating, Boolean published, List<String> comments) {
    this.id = id;
    this.response = response;
    this.rating = rating;
    this.published = published;
    if (comments.isEmpty()) {
      this.comments = new ArrayList<>();
    } else {
      this.comments = new ArrayList<>(comments);
    }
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
    this.comments = new ArrayList<>();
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

  /** Adds a comment to the response. */
  public void addComment(String comment) {
    this.comments.add(comment);
  }

  /** Returns the list of comments associated with the response. */
  public List<String> getComments() {
    return new ArrayList<>(comments);
  }

  /** Sets the list of comments associated with the response. */
  public void setComments(List<String> comments) {
    this.comments.clear();
    if (comments != null) {
      this.comments.addAll(comments);
    }
  }

  /**
   * Adds a like to the response. If the user has already liked, nothing happens. If the user has
   * previously disliked, the dislike is removed.
   *
   * @param userId The user's ID who liked the response.
   */
  public void like(String userId) {
    this.rating.addLike(userId);
  }

  /**
   * Adds a dislike to the response. If the user has already disliked, nothing happens. If the user
   * has previously liked, the like is removed.
   *
   * @param userId The user's ID who disliked the response.
   */
  public void dislike(String userId) {
    this.rating.addDislike(userId);
  }
}
