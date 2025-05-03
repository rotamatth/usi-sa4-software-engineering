package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.TopicStatistic;

/**
 * Data Transfer Object (DTO) for topic statistics, specifically the average exercise grade.
 *
 * @param averageExerciseGrade The average grade of exercises within the topic
 */
public record TopicStatisticDTO(Double averageExerciseGrade) {

  /**
   * Constructor to create a TopicStatisticDTO from a TopicStatistic object.
   *
   * @param topicStatistic The TopicStatistic object to convert
   */
  public TopicStatisticDTO(TopicStatistic topicStatistic) {
    this(topicStatistic.averageExerciseGrade());
  }
}
