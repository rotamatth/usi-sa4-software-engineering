package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.List;
import java.util.Set;

/**
 * Represents statistics for an exercise, including the number of students, correct attempts,
 * attempted students, average grade, and a list of student names.
 *
 * @param totalStudent Total number of students
 * @param correctAttempt Number of correct attempts
 * @param NoStudentAttempted Number of students who attempted the exercise
 * @param averageGrade Average grade for the exercise
 * @param studentNames List of names of students who attempted the exercise
 */
public record ExerciseStatistic(
    Integer totalStudent,
    int correctAttempt,
    int NoStudentAttempted,
    double averageGrade,
    List<String> studentNames,
    Set<String> studentUids) {

  /** Constructor for updating stats */
  public static ExerciseStatistic newStats(
      Integer newTotalStudent,
      int newCorrectAttempt,
      int newNoStudentAttempted,
      double newAverageGrade,
      List<String> newStudentNames,
      Set<String> newStudentUids) {
    return new ExerciseStatistic(
        newTotalStudent,
        newCorrectAttempt,
        newNoStudentAttempted,
        newAverageGrade,
        newStudentNames,
        newStudentUids);
  }
}
