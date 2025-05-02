package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;

public record ExerciseStatsDTO(ExerciseStatistic statistic) {
    /**
     * Constructs an ExerciseStatsDTO from an ExerciseStatistic entity.
     *
     * @param statistic the ExerciseStatistic entity to convert into a DTO
     */
    public ExerciseStatsDTO(ExerciseStatistic statistic) {
        this.statistic = statistic;
    }
}
