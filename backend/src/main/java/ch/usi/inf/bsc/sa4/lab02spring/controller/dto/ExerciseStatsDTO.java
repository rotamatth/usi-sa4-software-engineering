package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO representing statistics for a specific exercise.
 *
 * @param exerciseId        the ID of the exercise
 * @param title             the title of the exercise
 * @param totalAttempts     the total number of attempts made on the exercise
 * @param completedAttempts the number of attempts that were completed (not drafts or abandoned)
 * @param avgScore          the average score across all completed attempts (expressed as percentage like 75.0)
 */
public record ExerciseStatsDTO(
    String exerciseId, String title, int totalAttempts, int completedAttempts, double avgScore) {}
