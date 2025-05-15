package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("Statistic Service Tests for User")
@ExtendWith(MockitoExtension.class)
class StatisticServiceUserTest {

  @Mock private UserService userService;
  @Mock private AttemptService attemptService;
  @Mock private ExerciseService exerciseService;
  @Mock private UserRepository userRepository;

  @InjectMocks private StatisticService statisticService;

  private static final String USER_ID = "user123";

  @Test
  @DisplayName("updateStatistics returns null when user not found")
  void testUpdateStatistics_UserNotFound() {
    // Arrange
    when(userService.getById(USER_ID)).thenReturn(Optional.empty());

    // Act
    User result = statisticService.updateStatistics(USER_ID);

    // Assert
    assertNull(result);
    verify(userRepository, never()).save(any());
  }

  @Test
  @DisplayName("updateStatistics updates stats correctly when user exists")
  void testUpdateStatistics_UserExists() {
    // Arrange
    User mockUser = mock(User.class);
    when(mockUser.getId()).thenReturn(USER_ID);
    when(userService.getById(USER_ID)).thenReturn(Optional.of(mockUser));

    List<Attempt> attempts = List.of(mock(Attempt.class), mock(Attempt.class), mock(Attempt.class));
    when(attemptService.getByUserId(USER_ID)).thenReturn(attempts);

    List<Exercise> completedExercises = List.of(mock(Exercise.class), mock(Exercise.class));
    when(exerciseService.getCompletedExercise(USER_ID)).thenReturn(completedExercises);

    List<Exercise> allExercises =
        List.of(
            mock(Exercise.class), mock(Exercise.class), mock(Exercise.class), mock(Exercise.class));
    when(exerciseService.getAllExercises()).thenReturn(allExercises);

    // Act
    statisticService.updateStatistics(USER_ID);

    // Assert
    ArgumentCaptor<Statistics> statsCaptor = ArgumentCaptor.forClass(Statistics.class);
    verify(mockUser).updateStats(statsCaptor.capture());
    Statistics stats = statsCaptor.getValue();

    assertEquals(3, stats.total());
    assertEquals(2, stats.correct());
    assertEquals(1, stats.incorrect());
    assertEquals(4, stats.totalExercisesAssigned());
    assertEquals(50.0, stats.completionRate());
    verify(userRepository).save(mockUser);
  }

  @Test
  @DisplayName("updateStatistics handles zero total exercises correctly")
  void testUpdateStatistics_ZeroTotalExercises() {
    // Arrange
    User mockUser = mock(User.class);
    when(mockUser.getId()).thenReturn(USER_ID);
    when(userService.getById(USER_ID)).thenReturn(Optional.of(mockUser));

    when(attemptService.getByUserId(USER_ID)).thenReturn(List.of());
    when(exerciseService.getCompletedExercise(USER_ID)).thenReturn(List.of());
    when(exerciseService.getAllExercises()).thenReturn(List.of());

    // Act
    statisticService.updateStatistics(USER_ID);

    // Assert
    ArgumentCaptor<Statistics> statsCaptor = ArgumentCaptor.forClass(Statistics.class);
    verify(mockUser).updateStats(statsCaptor.capture());
    Statistics stats = statsCaptor.getValue();

    assertEquals(0, stats.total());
    assertEquals(0, stats.correct());
    assertEquals(0, stats.incorrect());
    assertEquals(0, stats.totalExercisesAssigned());
    assertEquals(0.0, stats.completionRate());
    verify(userRepository).save(mockUser);
  }
}
