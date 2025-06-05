package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.time.Instant;
import java.util.*;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

@DisplayName("Exercise Service Tests")
class ExerciseServiceTest {

  @Mock private ExerciseRepository exerciseRepository;

  @Mock private AttemptRepository attemptRepository;

  @Mock private AttemptService attemptService;

  @InjectMocks private ExerciseService exerciseService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  @DisplayName("Should return exercise when exercise exists")
  void testgetExerciseExist() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));

    // Act
    Optional<Exercise> result = exerciseService.getExercise(exerciseId);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
  }

  @Test
  @DisplayName("Should return empty when exercise does not exist")
  void testgetExerciseNotExist() {
    // Arrange
    String exerciseId = "non-existent-id";
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result = exerciseService.getExercise(exerciseId);

    // Assert
    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("Should return modified exercise when closing draft mode")
  void testcloseDraftMode() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.closeDraftMode(exerciseId, null, null);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should return completed exercises for user")
  void testGetCompletedExercise() {
    // Arrange
    String userId = "user-id";
    Exercise exercise1 =
        new Exercise(
            "exercise1-id",
            null,
            "test-title1",
            "test-description1",
            "",
            new ArrayList<VariableQuestion>(),
            new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<String>(), new HashSet<>()),
            false);
    Exercise exercise2 =
        new Exercise(
            "exercise2-id",
            null,
            "test-title2",
            "test-description2",
            "",
            new ArrayList<VariableQuestion>(),
            new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<String>(), new HashSet<>()),
            false);
    Attempt attempt1 = new Attempt(userId, exercise1.getId(), new ArrayList<>(), new ArrayList<>());
    attempt1.setSuccessful(true);

    when(exerciseRepository.findAll()).thenReturn(List.of(exercise1, exercise2));
    when(attemptRepository.findByUseridContaining(userId)).thenReturn(List.of(attempt1));

    // Act
    List<Exercise> result = exerciseService.getCompletedExercise(userId);

    // Assert
    assertEquals(1, result.size());
    assertEquals(exercise1, result.get(0));
  }

  @Test
  @DisplayName("Should create empty exercise")
  void testCreateEmptyExercise() {
    // Arrange
    String topicId = "test-id";
    CreateExerciseDTO dto = new CreateExerciseDTO("test-title", "test-description");
    Exercise expectedExercise = new Exercise("test-title", "test-description");

    when(exerciseRepository.save(any(Exercise.class))).thenReturn(expectedExercise);

    // Act
    Exercise result = exerciseService.createEmptyExercise(topicId, dto);

    // Assert
    assertEquals(expectedExercise, result);
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should change title of exercise")
  void testChangeTitle() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("old-title", "test-description");
    String newTitle = "new-title";

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.changeTitle(exerciseId, newTitle);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should change description of exercise")
  void testChangeDescription() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "old-description");
    String newDescription = "new-description";

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.changeDescription(exerciseId, newDescription);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist or is not in draft mode for closeDraftMode")
  void testcloseDraftModeNotFoundOrNotDraft() {
    // Arrange
    String exerciseId = "non-existent-id";

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.closeDraftMode(exerciseId, null, null);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.closeDraftMode(exerciseId, null, null);

    // Assert
    assertTrue(result2.isEmpty());
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist or is not in draft mode for changeTitle")
  void testchangeTitleNotFoundOrNotDraft() {
    // Arrange
    String exerciseId = "non-existent-id";
    String newTitle = "new-title";

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.changeTitle(exerciseId, newTitle);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.changeTitle(exerciseId, newTitle);

    // Assert
    assertTrue(result2.isEmpty());
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist or is not in draft mode for changeDescription")
  void testchangeDescriptionNotFoundOrNotDraft() {
    // Arrange
    String exerciseId = "non-existent-id";
    String newDescription = "new-description";

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.changeDescription(exerciseId, newDescription);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.changeDescription(exerciseId, newDescription);

    // Assert
    assertTrue(result2.isEmpty());
  }

  @Test
  @DisplayName("Should change exercise time successfully")
  void testChangeTimeSuccess() {
    String eid = "exercise-id";
    Instant start = Instant.now();
    Instant end = Instant.now().plusSeconds(3600);
    Exercise exercise = new Exercise("title", "desc");
    when(exerciseRepository.findById(eid)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);
    Optional<Exercise> result = exerciseService.changeTime(eid, start, end);
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should return empty when changing time for non-existent exercise")
  void testChangeTimeNotFound() {
    String eid = "exercise-id";
    Instant start = Instant.now();
    Instant end = Instant.now().plusSeconds(3600);
    when(exerciseRepository.findById(eid)).thenReturn(Optional.empty());
    Optional<Exercise> result = exerciseService.changeTime(eid, start, end);
    assertTrue(result.isEmpty());
  }
}
