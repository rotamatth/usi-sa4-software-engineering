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
   * @param new_total new total count
   * @param new_correct new count of correct answers
   * @param new_incorrect new count of incorrect answers
   * @param new_totalExercisesAssigned new count of assigned exercises
   * @param new_completionRate new completion rate value
   * @return a new Statistics instance with the specified values
   */
  public Statistics newStats(
      Integer new_total,
      int new_correct,
      int new_incorrect,
      int new_totalExercisesAssigned,
      double new_completionRate) {
    return new Statistics(
        new_total, new_correct, new_incorrect, new_totalExercisesAssigned, new_completionRate);
  }
}
