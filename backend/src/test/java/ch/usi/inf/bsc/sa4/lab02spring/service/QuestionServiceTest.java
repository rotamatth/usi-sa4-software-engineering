package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMultipleChoiceQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

@DisplayName("Question Service Tests")
class QuestionServiceTest {

  @Mock private ExerciseRepository exerciseRepository;

  @InjectMocks private QuestionService questionService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  @DisplayName("Should return modified exercise when adding true/false question to draft exercise")
  void testaddTrueFalseQuestion() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    CreateTrueFalseQuestionDTO dto = new CreateTrueFalseQuestionDTO("Test question", true, null);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = questionService.addTrueFalseQuestion(exerciseId, dto);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName("Should add short answer question to draft exercise")
  void testAddShortAnswerQuestion() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    Set<String> keywords = Set.of("keyword1", "keyword2");
    CreateShortAnswerQuestionDTO dto =
        new CreateShortAnswerQuestionDTO(
            "Test question", String.valueOf(new java.util.ArrayList<>(keywords)), null);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = questionService.addShortAnswerQuestion(exerciseId, dto);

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
        new CreateMultipleChoiceQuestionDTO("Test question", options, correctOptions, null);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = questionService.addMultipleChoiceQuestion(exerciseId, dto);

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
    exercise.addQuestion(question1);
    exercise.addQuestion(question2);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = questionService.swapQuestions(exerciseId, 0, 1);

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
    exercise.addQuestion(question);

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = questionService.deleteQuestion(exerciseId, 0, null);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist or is not in draft mode for addShortAnswerQuestion")
  void testaddShortAnswerQuestionNotFoundOrNotDraft() {
    // Arrange
    String exerciseId = "non-existent-id";
    Set<String> keywords = Set.of("keyword1", "keyword2");
    CreateShortAnswerQuestionDTO dto =
        new CreateShortAnswerQuestionDTO(
            "Test question", String.valueOf(new java.util.ArrayList<>(keywords)), null);

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = questionService.addShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = questionService.addShortAnswerQuestion(exerciseId, dto);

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
        new CreateMultipleChoiceQuestionDTO("Test question", options, correctOptions, null);

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = questionService.addMultipleChoiceQuestion(exerciseId, dto);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = questionService.addMultipleChoiceQuestion(exerciseId, dto);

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
    Optional<Exercise> result1 = questionService.swapQuestions(exerciseId, 0, 1);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = questionService.swapQuestions(exerciseId, 0, 1);

    // Assert
    assertTrue(result2.isEmpty());

    // Case 3: Exercise exists and is in draft mode but indices are invalid
    Exercise draftExercise = new Exercise("test-title", "test-description");
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(draftExercise));

    // Act
    Optional<Exercise> result3 = questionService.swapQuestions(exerciseId, -1, 0);

    // Assert
    assertTrue(result3.isEmpty());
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
    Optional<Exercise> result1 = questionService.deleteQuestion(exerciseId, 0, null);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = questionService.deleteQuestion(exerciseId, 0, null);

    // Assert
    assertTrue(result2.isEmpty());

    // Case 3: Exercise exists and is in draft mode but index is invalid
    Exercise draftExercise = new Exercise("test-title", "test-description");
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(draftExercise));

    // Act
    Optional<Exercise> result3 = questionService.deleteQuestion(exerciseId, -1, null);

    // Assert
    assertTrue(result3.isEmpty());
  }

  @Test
  @DisplayName("Should set common text for question in draft exercise")
  void testSetCommonText() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    TrueFalseQuestion question = new TrueFalseQuestion("Q1", true);
    exercise.addQuestion(question);
    String commonText = "Common text for all variants";

    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
    when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

    // Act
    Optional<Exercise> result = questionService.setCommonText(exerciseId, 0, commonText);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(exercise, result.get());
    verify(exerciseRepository).save(any(Exercise.class));
  }

  @Test
  @DisplayName(
      "Should return empty when exercise does not exist, is not in draft mode, or question index is invalid for setCommonText")
  void testSetCommonTextNotFoundOrNotDraftOrInvalidIndex() {
    // Arrange
    String exerciseId = "non-existent-id";
    String commonText = "Common text for all variants";

    // Case 1: Exercise does not exist
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.empty());

    // Act
    Optional<Exercise> result1 = questionService.setCommonText(exerciseId, 0, commonText);

    // Assert
    assertTrue(result1.isEmpty());

    // Case 2: Exercise exists but is not in draft mode
    Exercise nonDraftExercise = new Exercise("test-title", "test-description");
    nonDraftExercise.closeDraftMode();
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(nonDraftExercise));

    // Act
    Optional<Exercise> result2 = questionService.setCommonText(exerciseId, 0, commonText);

    // Assert
    assertTrue(result2.isEmpty());

    // Case 3: Exercise exists and is in draft mode but question index is invalid
    Exercise draftExercise = new Exercise("test-title", "test-description");
    when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(draftExercise));

    // Act
    Optional<Exercise> result3 = questionService.setCommonText(exerciseId, -1, commonText);

    // Assert
    assertTrue(result3.isEmpty());
  }
}
