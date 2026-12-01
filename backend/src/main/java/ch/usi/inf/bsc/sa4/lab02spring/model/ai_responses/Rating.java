package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import static ch.usi.inf.bsc.sa4.lab02spring.utils.VoteType.DISLIKE;
import static ch.usi.inf.bsc.sa4.lab02spring.utils.VoteType.LIKE;

import ch.usi.inf.bsc.sa4.lab02spring.utils.VoteType;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.annotation.PersistenceCreator;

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
   * Constructor for creating a new Rating with the given map of voters.
   *
   * @param voters the map of voters
   */
  @PersistenceCreator
  public Rating(Map<String, VoteType> voters) {
    if (voters == null) {
      this.voters = new HashMap<>();
    } else {
      this.voters = new HashMap<>(voters);
    }
  }

  /**
   * Gets the number of likes of this rating.
   *
   * @return the number of likes
   */
  public int getLikes() {
    return (int) voters.values().stream().filter(vote -> vote == LIKE).count();
  }

  /**
   * Gets the number of dislikes of this rating.
   *
   * @return the number of dislikes
   */
  public int getDislikes() {
    return (int) voters.values().stream().filter(vote -> vote == DISLIKE).count();
  }

  /**
   * Increments the number of likes by one. If the user has already liked, nothing happens, and if
   * they disliked, the dislike is also removed
   */
  public void addLike(String userId) {
    voters.put(userId, LIKE);
  }

  /**
   * Increments the number of dislikes by one. If the user has already disliked, nothing happens,
   * and if they liked, the like is also removed
   */
  public void addDislike(String userId) {
    voters.put(userId, DISLIKE);
  }

  /**
   * Get the voters of this rating.
   *
   * @return a map of user IDs to their vote types
   */
  public Map<String, VoteType> getVoters() {
    return new HashMap<>(voters);
  }
}
