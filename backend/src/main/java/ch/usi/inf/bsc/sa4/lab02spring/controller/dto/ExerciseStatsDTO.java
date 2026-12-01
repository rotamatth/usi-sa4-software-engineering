package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.GenericQuestionStats;
import java.util.List;

/**
 * DTO representing the statistics of an exercise.
 *
 * @param statistic the statistics associated with the exercise
 */
public record ExerciseStatsDTO(
    ExerciseStatistic statistic, List<GenericQuestionStats> questionStatistic) {}
