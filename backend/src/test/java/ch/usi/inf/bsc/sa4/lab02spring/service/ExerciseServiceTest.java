package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.*;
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
  @DisplayName("Should return exercise with feedback when exercise and attempt exist")
  void testgetSpecificExerciseWithFeedback() {
    // Arrange
    String exerciseId = "test-id";
    String userId = "user-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    Attempt attempt = new Attempt(userId, exerciseId, new ArrayList<>());
    attempt.setSuccessful(true);
    attempt.setFeedback("Good job!");

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(attemptRepository.findByUseridContaining(userId)).thenReturn(List.of(attempt));

    // Act
    Map<String, Object> result =
        exerciseService.getSpecificExerciseWithFeedback(exerciseId, userId);

    // Assert
    assertEquals(Optional.of(exercise), result.get("exercise"));
    assertEquals("Good job!", result.get("feedback"));
  }

  @Test
  @DisplayName(
      "Should return empty exercise and error message when exercise not found or not completed successfully")
  void testgetSpecificExerciseWithFeedbackNotFound() {
    // Arrange
    String exerciseId = "non-existent-id";
    String userId = "user-id";
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());
    when(attemptRepository.findByUseridContaining(userId)).thenReturn(new ArrayList<>());

    // Act
    Map<String, Object> result =
        exerciseService.getSpecificExerciseWithFeedback(exerciseId, userId);

    // Assert
    assertEquals(Optional.empty(), result.get("exercise"));
    assertEquals("Exercise not found or not completed successfully", result.get("feedback"));
  }

  @Test
  @DisplayName("Should return modified exercise when adding true/false question to draft exercise")
  void testaddTrueFalseQuestion() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    CreateTrueFalseQuestionDTO dto = new CreateTrueFalseQuestionDTO("Test question", true);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.addTrueFalseQuestion(exerciseId, dto);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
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
    Optional<Exercise> result = exerciseService.closeDraftMode(exerciseId);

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
            "exercise1-id", null, "test-title1", "test-description1", "", new ArrayList<>(), false);
    Exercise exercise2 =
        new Exercise(
            "exercise2-id", null, "test-title2", "test-description2", "", new ArrayList<>(), false);
    Attempt attempt1 = new Attempt(userId, exercise1.getId(), new ArrayList<>());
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
  @DisplayName("Should add short answer question to draft exercise")
  void testAddShortAnswerQuestion() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    Set<String> keywords = Set.of("keyword1", "keyword2");
    CreateShortAnswerQuestionDTO dto = new CreateShortAnswerQuestionDTO("Test question", keywords);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.addShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should add multiple choice question to draft exercise")
  void testAddMultipleChoiceQuestion() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    List<String> options = List.of("option1", "option2", "option3");
    Set<Integer> correctOptions = Set.of(0, 2);
    CreateMultipleChoiceQuestionDTO dto =
        new CreateMultipleChoiceQuestionDTO("Test question", options, correctOptions);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.addMultipleChoiceQuestion(exerciseId, dto);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should swap questions in draft exercise")
  void testSwapQuestions() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    TrueFalseQuestion question1 = new TrueFalseQuestion("Q1", true);
    TrueFalseQuestion question2 = new TrueFalseQuestion("Q2", false);
    exercise.getQuestions().add(question1);
    exercise.getQuestions().add(question2);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.swapQuestions(exerciseId, 0, 1);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should delete question from draft exercise")
  void testDeleteQuestion() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    TrueFalseQuestion question = new TrueFalseQuestion("Q1", true);
    exercise.getQuestions().add(question);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = exerciseService.deleteQuestion(exerciseId, 0);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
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
  @DisplayName("Should delete exercise")
  void testDeleteExercise() {
    // Arrange
    String exerciseId = "test-id";

    // Act
    exerciseService.deleteExercise(exerciseId);

    // Assert
    verify(exerciseRepository).deleteById(exerciseId);
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist or is not in draft mode for addShortAnswerQuestion")
  void testaddShortAnswerQuestionNotFoundOrNotDraft() {
    // Arrange
    String exerciseId = "non-existent-id";
    Set<String> keywords = Set.of("keyword1", "keyword2");
    CreateShortAnswerQuestionDTO dto = new CreateShortAnswerQuestionDTO("Test question", keywords);

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.addShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.addShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertTrue(result2.isEmpty());
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist or is not in draft mode for addMultipleChoiceQuestion")
  void testaddMultipleChoiceQuestionNotFoundOrNotDraft() {
    // Arrange
    String exerciseId = "non-existent-id";
    List<String> options = List.of("option1", "option2", "option3");
    Set<Integer> correctOptions = Set.of(0, 2);
    CreateMultipleChoiceQuestionDTO dto =
        new CreateMultipleChoiceQuestionDTO("Test question", options, correctOptions);

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.addMultipleChoiceQuestion(exerciseId, dto);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.addMultipleChoiceQuestion(exerciseId, dto);

    // Assert
    assertTrue(result2.isEmpty());
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist, is not in draft mode, or indices are invalid for swapQuestions")
  void testswapQuestionsNotFoundOrNotDraftOrInvalidIndices() {
    // Arrange
    String exerciseId = "non-existent-id";

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.swapQuestions(exerciseId, 0, 1);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.swapQuestions(exerciseId, 0, 1);

    // Assert
    assertTrue(result2.isEmpty());

    // Case 3: Exercise exists and is in draft mode but indices are invalid
    Exercise draftExercise = new Exercise("test-title", "test-description");
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(draftExercise));

    // Act
    Optional<Exercise> result3 = exerciseService.swapQuestions(exerciseId, -1, 0);

    // Assert
    assertTrue(result3.isEmpty());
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
    Optional<Exercise> result1 = exerciseService.closeDraftMode(exerciseId);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.closeDraftMode(exerciseId);

    // Assert
    assertTrue(result2.isEmpty());
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist, is not in draft mode, or index is invalid for deleteQuestion")
  void testdeleteQuestionNotFoundOrNotDraftOrInvalidIndex() {
    // Arrange
    String exerciseId = "non-existent-id";

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = exerciseService.deleteQuestion(exerciseId, 0);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = exerciseService.deleteQuestion(exerciseId, 0);

    // Assert
    assertTrue(result2.isEmpty());

    // Case 3: Exercise exists and is in draft mode but index is invalid
    Exercise draftExercise = new Exercise("test-title", "test-description");
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(draftExercise));

    // Act
    Optional<Exercise> result3 = exerciseService.deleteQuestion(exerciseId, -1);

    // Assert
    assertTrue(result3.isEmpty());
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
}
