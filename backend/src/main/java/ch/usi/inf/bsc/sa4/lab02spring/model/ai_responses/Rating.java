package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import java.util.HashMap;
import java.util.Map;

/** Represents a rating with the number of likes and dislikes. */
public class Rating {

  /** The number of likes. */
  private int likes;

  /** The number of dislikes. */
  private int dislikes;

  /**
   * Stored the ID of users who have voted along with the information whether they liked or
   * disliked.
   */
  private final Map<String, VoteType> voters;

  /** Constructor for creating a new Rating with default values, i.e., 0 likes and 0 dislikes. */
  public Rating() {
    this.likes = 0;
    this.dislikes = 0;
    this.voters = new HashMap<>();
  }

  /**
   * Gets the number of likes.
   *
   * @return the number of likes
   */
  public int getLikes() {
    return likes;
  }

  /**
   * Gets the number of dislikes.
   *
   * @return the number of dislikes
   */
  public int getDislikes() {
    return dislikes;
  }

  /**
   * Increments the number of likes by one. If the user has already liked, nothing happens, and if
   * they disliked, the dislike is also removed
   */
  public void addLike(String userId) {
    // Check if the user has already voted
    if (voters.containsKey(userId)) {
      VoteType voteType = voters.get(userId);
      if (voteType == VoteType.LIKE) {
        // User has already liked, do nothing
        return;
      } else {
        // User has disliked, remove the dislike
        --dislikes;
      }
    }
    // Add the like
    voters.put(userId, VoteType.LIKE);
    ++likes;
  }

  /**
   * Increments the number of dislikes by one. If the user has already disliked, nothing happens,
   * and if they liked, the like is also removed
   */
  public void addDislike(String userId) {
    // Check if the user has already voted
    if (voters.containsKey(userId)) {
      VoteType voteType = voters.get(userId);
      if (voteType == VoteType.DISLIKE) {
        // User has already disliked, do nothing
        return;
      } else {
        // User has liked, remove the like
        --likes;
      }
    }
    // Add the dislike
    voters.put(userId, VoteType.DISLIKE);
    ++dislikes;
  }

  /**
   * Remove the vote of a user. If the user has already voted, the vote is removed; otherwise
   * nothing happens.
   */
  public void removeVote(String userId) {
    if (voters.containsKey(userId)) {
      VoteType voteType = voters.get(userId);
      if (voteType == VoteType.LIKE) {
        --likes;
      } else {
        --dislikes;
      }
      voters.remove(userId);
    }
  }
}
