package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public record ExerciseStatsDTO(
        String exerciseId,
        String title,
        int totalAttempts,
        int completedAttempts,
        double avgScore
) {
}