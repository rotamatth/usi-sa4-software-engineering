package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.TopicStatistic;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("Statistic Service Tests for Topic")
@ExtendWith(MockitoExtension.class)
class StatisticServiceTopicTest {

  @Mock private TopicService topicService;

  @InjectMocks private StatisticService statisticService;

  private static final String TOPIC_ID = "topic123";

  @Test
  @DisplayName("Should return TopicStatistic with 0.0 average grade when no exercises are present")
  void testGetTopicStatistics_NoExercises() {
    // Arrange
    when(topicService.getAllExercisesNotDraft(TOPIC_ID)).thenReturn(List.of());

    // Act
    TopicStatistic result = statisticService.getTopicStatistics(TOPIC_ID);

    // Assert
    assertEquals(
        0.0,
        result.averageExerciseGrade(),
        "Average grade should be 0.0 when no exercises are present");
  }

  @Test
  @DisplayName("Should return TopicStatistic with correct average grade when exercises are present")
  void testGetTopicStatistics_WithExercises() {
    // Arrange
    Exercise exercise1 = new Exercise("exercise1", "");
    exercise1.updateStats(new ExerciseStatistic(0, 0, 0, 85.0, List.of(), Set.of()));

    Exercise exercise2 = new Exercise("exercise2", "");
    exercise2.updateStats(new ExerciseStatistic(0, 0, 0, 95.0, List.of(), Set.of()));

    when(topicService.getAllExercisesNotDraft(TOPIC_ID)).thenReturn(List.of(exercise1, exercise2));

    // Act
    TopicStatistic result = statisticService.getTopicStatistics(TOPIC_ID);

    // Assert
    assertEquals(
        90.0,
        result.averageExerciseGrade(),
        "Average grade should be the mean of all exercise grades");
  }
}
