package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import java.util.HashMap;
import java.util.Map;

/** Represents a rating with the number of likes and dislikes. */
public class Rating {

  /**
   * Stored the ID of users who have voted along with the information whether they liked or
   * disliked.
   */
  private final Map<String, VoteType> voters;

  /** Constructor for creating a new Rating with default values, i.e., 0 likes and 0 dislikes. */
  public Rating() {
    this.voters = new HashMap<>();
  }

  /**
   * Gets the number of likes of this rating.
   *
   * @return the number of likes
   */
  public int getLikes() {
    return (int) voters.values().stream().filter(vote -> vote == VoteType.LIKE).count();
  }

  /**
   * Gets the number of dislikes of this rating.
   *
   * @return the number of dislikes
   */
  public int getDislikes() {
    return (int) voters.values().stream().filter(vote -> vote == VoteType.DISLIKE).count();
  }

  /**
   * Increments the number of likes by one. If the user has already liked, nothing happens, and if
   * they disliked, the dislike is also removed
   */
  public void addLike(String userId) {
    voters.put(userId, VoteType.LIKE);
  }

  /**
   * Increments the number of dislikes by one. If the user has already disliked, nothing happens,
   * and if they liked, the like is also removed
   */
  public void addDislike(String userId) {
    voters.put(userId, VoteType.DISLIKE);
  }

  /**
   * Remove the vote of a user. If the user has already voted, the vote is removed; otherwise
   * nothing happens.
   */
  public void removeVote(String userId) {
    voters.remove(userId);
  }
}
