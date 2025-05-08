package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

/** Represents a rating with the number of likes and dislikes. */
public record Rating(int likes, int dislikes) {

  /**
   * Calculates the percentage of likes out of the total number of ratings.
   *
   * @return the percentage of likes as a double
   */
  public double percentage() {
    return (double) likes / (likes + dislikes);
  }
}
