package ch.usi.inf.bsc.sa4.lab02spring.model;

/**
 * Represents user or system statistics related to exercises and completion performance.
 *
 * @param total total number of attempts or actions
 * @param correct number of correct answers
 * @param incorrect number of incorrect answers
 * @param totalExercisesAssigned total number of exercises assigned
 * @param completionRate percentage of exercises completed
 */
public record Statistics(
    Integer total, int correct, int incorrect, int totalExercisesAssigned, double completionRate) {

  /**
   * Creates a new Statistics instance with updated values.
   *
   * @param newTotal new total count
   * @param newCorrect new count of correct answers
   * @param newIncorrect new count of incorrect answers
   * @param newTotalExercisesAssigned new count of assigned exercises
   * @param newCompletionRate new completion rate value
   * @return a new Statistics instance with the specified values
   */
  public static Statistics newStats(
      Integer newTotal,
      int newCorrect,
      int newIncorrect,
      int newTotalExercisesAssigned,
      double newCompletionRate) {
    return new Statistics(
            newTotal, newCorrect, newIncorrect, newTotalExercisesAssigned, newCompletionRate);
  }
}
