package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

/** Represents a rating with the number of likes and dislikes. */
public class Rating {

  /** The number of likes. */
  private int likes;

  /** The number of dislikes. */
  private int dislikes;

  /** Constructor for creating a new Rating with default values, i.e., 0 likes and 0 dislikes . */
  public Rating() {
    this.likes = 0;
    this.dislikes = 0;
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
   * Increments the number of likes by one.
   *
   * @return the new number of likes
   */
  public int addLike() {
    return ++likes;
  }

  /**
   * Increments the number of dislikes by one.
   *
   * @return the new number of dislikes
   */
  public int addDislike() {
    return ++dislikes;
  }

  /**
   * Calculates the percentage of likes out of the total number of ratings.
   *
   * @return the percentage of likes as a double
   */
  public double percentage() {
    return (double) likes / (likes + dislikes);
  }
}
