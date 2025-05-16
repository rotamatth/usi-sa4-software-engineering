package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;

import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("Statistic Service Tests for Exercise")
@ExtendWith(MockitoExtension.class)
class StatisticServiceExerciseTest {

  @Mock private AttemptService attemptService;
  @Mock private ExerciseService exerciseService;
  @Mock private ExerciseRepository exerciseRepository;

  @InjectMocks private StatisticService statisticService;

  private static final String EXERCISE_ID = "ex123";

  @Test
  @DisplayName("updateExerciseStatistics updates stats and saves when exercise exists")
  void testUpdateExerciseStatistics_WhenExercisePresent() {
    // Arrange
    when(attemptService.getAllCorrectAttemptsPerExercise(EXERCISE_ID)).thenReturn(3);
    Set<String> solvedUids = Set.of("u1", "u2");
    when(attemptService.getUidsOfSolvedStudents(EXERCISE_ID)).thenReturn(solvedUids);
    when(attemptService.getAllUserThatAttempted(EXERCISE_ID)).thenReturn(Set.of("u1", "u2", "u3"));
    when(attemptService.getAverageGrade(EXERCISE_ID)).thenReturn(75.0);
    List<String> passedNames = List.of("Alice", "Bob");
    when(attemptService.getUserNamesPassed(solvedUids)).thenReturn(passedNames);

    Exercise mockExercise = mock(Exercise.class);
    when(exerciseService.getExercise(EXERCISE_ID)).thenReturn(Optional.of(mockExercise));

    // Act
    statisticService.updateExerciseStatistics(EXERCISE_ID);

    // Assert
    ArgumentCaptor<ExerciseStatistic> captor = ArgumentCaptor.forClass(ExerciseStatistic.class);
    verify(mockExercise).updateStats(captor.capture());
    ExerciseStatistic stats = captor.getValue();
    assertEquals(2, stats.totalStudent());
    assertEquals(3, stats.correctAttempt());
    assertEquals(3, stats.noStudentAttempted());
    assertEquals(75.0, stats.averageGrade());
    assertEquals(passedNames, stats.studentNames());
    verify(exerciseRepository).save(mockExercise);
  }

  @Test
  @DisplayName("getNumberOfCorrectAnswersPerQuestion merges and counts correctly")
  void testGetNumberOfCorrectAnswersPerQuestion() {
    // Prepare input answers
    List<List<CheckedAnswer>> answers =
        Arrays.asList(
            Arrays.asList(
                new CheckedAnswer(true, ""),
                new CheckedAnswer(false, ""),
                new CheckedAnswer(false, "")),
            Arrays.asList(
                new CheckedAnswer(true, ""),
                new CheckedAnswer(false, ""),
                new CheckedAnswer(false, "")));
    when(attemptService.getAllUserThatAttempted(EXERCISE_ID)).thenReturn(Set.of("u1", "u2"));

    Attempt a1 = mock(Attempt.class);
    when(a1.getUserid()).thenReturn("u1");
    when(a1.getCheckedAnswers())
        .thenReturn(
            Arrays.asList(
                new CheckedAnswer(true, ""),
                new CheckedAnswer(false, ""),
                new CheckedAnswer(false, "")));

    Attempt a2 = mock(Attempt.class);
    when(a2.getUserid()).thenReturn("u2");
    when(a2.getCheckedAnswers())
        .thenReturn(
            Arrays.asList(
                new CheckedAnswer(false, ""),
                new CheckedAnswer(true, ""),
                new CheckedAnswer(true, "")));

    when(attemptService.getAttemptsByExerciseId(EXERCISE_ID)).thenReturn(Arrays.asList(a1, a2));

    // Act
    List<Integer> result =
        statisticService.getNumberOfCorrectAnswersPerQuestion(answers, EXERCISE_ID);

    // Assert: question0 -> 1, question1 -> 1, question2 -> 1
    assertEquals(Arrays.asList(1, 1, 1), result);
  }

  @Test
  @DisplayName("getStatsAtIndex computes correct counts and percentages")
  void testGetStatsAtIndex() {
    List<List<CheckedAnswer>> answers =
        Arrays.asList(
            Arrays.asList(new CheckedAnswer(true, ""), new CheckedAnswer(false, "")),
            Arrays.asList(new CheckedAnswer(false, ""), new CheckedAnswer(true, "")),
            Arrays.asList(new CheckedAnswer(true, ""), new CheckedAnswer(true, "")));
    when(attemptService.getAllUserThatAttempted(EXERCISE_ID)).thenReturn(Set.of("u1", "u2", "u3"));

    int index = 1;
    int correctAnswersNumber = 2;

    // Act
    GenericQuestionStats stats =
        statisticService.getStatsAtIndex(answers, index, correctAnswersNumber, EXERCISE_ID);

    // Assert
    assertEquals(2, stats.numberOfCorrectAnswersOfAllAttempts());
    assertEquals(3, stats.totalNumberOfAnswers());
    assertEquals((double) correctAnswersNumber / 3 * 100, stats.averageCorrectAnswers());
    assertEquals(correctAnswersNumber, stats.howManyStudentsAnsweredThisCorrectly());
    assertEquals((double) correctAnswersNumber / 3 * 100, stats.averageSuccessRate());
  }

  @Test
  @DisplayName("getQuestionStatistics returns empty list when no exercise present")
  void testGetQuestionStatistics_NoExercise() {
    when(exerciseService.getExercise(EXERCISE_ID)).thenReturn(Optional.empty());

    // Act
    List<GenericQuestionStats> statsList = statisticService.getQuestionStatistics(EXERCISE_ID);

    // Assert
    assertTrue(statsList.isEmpty());
  }

  @Test
  @DisplayName(
      "getQuestionStatistics returns stats list with default stats when exercise exists but data is empty")
  void testGetQuestionStatistics_WithExercise() {
    Exercise mockExercise = mock(Exercise.class);
    when(exerciseService.getExercise(EXERCISE_ID)).thenReturn(Optional.of(mockExercise));
    // Act
    List<GenericQuestionStats> statsList = statisticService.getQuestionStatistics(EXERCISE_ID);

    // Assert
    assertNotNull(statsList);
    assertEquals(1, statsList.size());
    GenericQuestionStats defaultStats = statsList.getFirst();
    assertEquals(0, defaultStats.numberOfCorrectAnswersOfAllAttempts());
    assertEquals(0, defaultStats.totalNumberOfAnswers());
    assertEquals(0.0, defaultStats.averageCorrectAnswers());
    assertEquals(0, defaultStats.howManyStudentsAnsweredThisCorrectly());
    assertEquals(0.0, defaultStats.averageSuccessRate());
  }

  @Test
  @DisplayName("updateExerciseStatistics does nothing when answers map is null")
  void testUpdateExerciseStatistics_NullAnswersMap() {
    // Arrange
    when(attemptService.getAllCorrectAttemptsPerExercise(EXERCISE_ID)).thenReturn(0);
    when(attemptService.getUidsOfSolvedStudents(EXERCISE_ID)).thenReturn(Collections.emptySet());
    when(attemptService.getAllUserThatAttempted(EXERCISE_ID)).thenReturn(Collections.emptySet());
    when(attemptService.getAverageGrade(EXERCISE_ID)).thenReturn(0.0);
    when(attemptService.getUserNamesPassed(Collections.emptySet())).thenReturn(List.of());

    Exercise ex = mock(Exercise.class);

    // Act
    statisticService.updateExerciseStatistics(EXERCISE_ID);

    verify(ex, never()).updateStats(any());
  }

  @Test
  @DisplayName("getStatsAtIndex throws IndexOutOfBounds for bad index")
  void testGetStatsAtIndex_BadIndex() {
    // Arrange
    List<List<CheckedAnswer>> answers =
        List.of(
            List.of(
                new CheckedAnswer(true, ""),
                new CheckedAnswer(false, ""),
                new CheckedAnswer(true, "")));
    when(attemptService.getAllUserThatAttempted(EXERCISE_ID)).thenReturn(Set.of("u1"));

    // Act & Assert
    assertThrows(
        IndexOutOfBoundsException.class,
        () -> statisticService.getStatsAtIndex(answers, 5, 1, EXERCISE_ID));
  }
}
