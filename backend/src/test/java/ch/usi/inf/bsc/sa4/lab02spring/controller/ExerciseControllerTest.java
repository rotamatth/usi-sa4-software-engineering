package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.service.ExerciseService;
import ch.usi.inf.bsc.sa4.lab02spring.service.QuestionService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@DisplayName("Exercise Controller Tests")
class ExerciseControllerTest {

  @Mock private ExerciseService exerciseService;

  @Mock private AttemptService attemptService;

  @Mock private QuestionService questionService;

  @InjectMocks private ExerciseController exerciseController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  @DisplayName("GetExercise should return the exercise if it exists")
  void testGetExerciseExists() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.getExercise(exerciseId);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(exercise.getTitle(), response.getBody().getTitle());
    assertEquals(exercise.getDescription(), response.getBody().getDescription());
    assertEquals(exercise.getQuestions(), response.getBody().getQuestions());
    assertEquals(exercise.isDraft(), response.getBody().isDraft());
  }

  @Test
  @DisplayName("When the exercise does not exist, getExercise should return Not Found")
  void testGetExerciseNotExist() {
    // Arrange
    String exerciseId = "non-existent-id";
    when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.getExercise(exerciseId);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("When successful, return the exercise with the newly-created true-false question")
  void testCreateTrueFalseQuestion() {
    // Arrange
    String exerciseId = "test-id";
    CreateTrueFalseQuestionDTO dto = new CreateTrueFalseQuestionDTO("Test question", true, null);
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(questionService.addTrueFalseQuestion(exerciseId, dto)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createTrueFalseQuestion(exerciseId, dto);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
    assertEquals(expectedDTO.getQuestions(), response.getBody().getQuestions());
    assertEquals(expectedDTO.isDraft(), response.getBody().isDraft());
  }

  @Test
  @DisplayName("When question creation fails, createTrueFalseQuestion should return Not Found")
  void testCreateTrueFalseQuestionFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    CreateTrueFalseQuestionDTO dto = new CreateTrueFalseQuestionDTO("Test question", true, null);
    when(questionService.addTrueFalseQuestion(exerciseId, dto)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createTrueFalseQuestion(exerciseId, dto);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName(
      "When successful, return the exercise with draft mode set to false and optional dates")
  void testCloseDraftMode() {
    // Arrange
    String exerciseId = "test-id";
    Instant startTime = LocalDateTime.of(2023, 10, 1, 10, 0).toInstant(ZoneOffset.UTC);
    Instant endTime = LocalDateTime.of(2023, 10, 15, 18, 0).toInstant(ZoneOffset.UTC);
    Exercise exercise = new Exercise("test-title", "test-description");
    exercise.closeDraftMode(); // Ensure draft mode is closed
    exercise.setStartTime(startTime);
    exercise.setEndTime(endTime);
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.closeDraftMode(exerciseId, startTime, endTime))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.closeDraftMode(exerciseId, startTime, endTime);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
    assertEquals(expectedDTO.getStartTime(), response.getBody().getStartTime());
    assertEquals(expectedDTO.getEndTime(), response.getBody().getEndTime());
    assertFalse(response.getBody().isDraft());
  }

  @Test
  @DisplayName("When closing draft mode fails, closeDraftMode should return Not Found")
  void testCloseDraftModeFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    when(exerciseService.closeDraftMode(exerciseId, null, null)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.closeDraftMode(exerciseId, null, null);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("Get all exercises should return a list of exercises")
  void testGetAllExercises() {
    // Arrange
    List<Exercise> exercises =
        Arrays.asList(
            new Exercise("title1", "description1"), new Exercise("title2", "description2"));
    when(exerciseService.getAllExercises()).thenReturn(exercises);

    // Act
    List<ExerciseDTO> result = exerciseController.getAllExercises();

    // Assert
    assertEquals(2, result.size());
    assertEquals("title1", result.get(0).getTitle());
    assertEquals("title2", result.get(1).getTitle());
  }

  @Test
  @DisplayName("Get completed exercises should return a list of completed exercises for a user")
  void testGetCompletedExercise() {
    // Arrange
    String userId = "user-id";
    List<Exercise> exercises =
        Arrays.asList(
            new Exercise("title1", "description1"), new Exercise("title2", "description2"));
    when(exerciseService.getCompletedExercise(userId)).thenReturn(exercises);

    // Act
    List<ExerciseDTO> result = exerciseController.getCompletedExercise(userId);

    // Assert
    assertEquals(2, result.size());
    assertEquals("title1", result.get(0).getTitle());
    assertEquals("title2", result.get(1).getTitle());
  }

  @Test
  @DisplayName("When successful, return the exercise with the newly-created short answer question")
  void testCreateShortAnswerQuestion() {
    // Arrange
    String exerciseId = "test-id";
    CreateShortAnswerQuestionDTO dto =
        new CreateShortAnswerQuestionDTO(
            "Test question", String.valueOf(Arrays.asList("keyword1", "keyword2")), null);
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(questionService.addShortAnswerQuestion(exerciseId, dto)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

  @Test
  @DisplayName("When question creation fails, createShortAnswerQuestion should return Not Found")
  void testCreateShortAnswerQuestionFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    CreateShortAnswerQuestionDTO dto =
        new CreateShortAnswerQuestionDTO(
            "Test question", String.valueOf(Arrays.asList("keyword1", "keyword2")), null);
    when(questionService.addShortAnswerQuestion(exerciseId, dto)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("Get exercise stats should return a list of attempts")
  void testGetExerciseStats() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.of(exercise));

    List<AnswerDTO> emptyAnswers = new ArrayList<>();
    List<Integer> emptyVariantsAnswered = new ArrayList<>();
    List<Attempt> attempts =
        Arrays.asList(
            new Attempt("user1", exerciseId, emptyAnswers, emptyVariantsAnswered),
            new Attempt("user2", exerciseId, emptyAnswers, emptyVariantsAnswered));
    attempts.get(0).setFeedback("Good job!");
    attempts.get(1).setFeedback("Try again!");

    when(attemptService.getAttemptsByExerciseId(exerciseId)).thenReturn(attempts);

    // Act
    ResponseEntity<List<AttemptDTO>> response = exerciseController.getExerciseStats(exerciseId);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(2, response.getBody().size());
  }

  @Test
  @DisplayName("When exercise doesn't exist, getExerciseStats should return Not Found")
  void testGetExerciseStatsNotFound() {
    // Arrange
    String exerciseId = "non-existent-id";
    when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<List<AttemptDTO>> response = exerciseController.getExerciseStats(exerciseId);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName(
      "When successful, return the exercise with the newly-created multiple choice question")
  void testCreateMultipleChoiceQuestion() {
    // Arrange
    String exerciseId = "test-id";
    CreateMultipleChoiceQuestionDTO dto =
        new CreateMultipleChoiceQuestionDTO(
            "Test question", Arrays.asList("option1", "option2"), Set.of(0), null);
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(questionService.addMultipleChoiceQuestion(exerciseId, dto))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createMultipleChoiceQuestion(exerciseId, dto);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

  @Test
  @DisplayName("When successful, return the exercise with the question deleted")
  void testDeleteQuestion() {
    // Arrange
    String exerciseId = "test-id";
    int questionIndex = 0;
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(questionService.deleteQuestion(exerciseId, questionIndex, null))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.deleteQuestion(exerciseId, questionIndex, null);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

  @Test
  @DisplayName("When question deletion fails, deleteQuestion should return Not Found")
  void testDeleteQuestionFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    int questionIndex = 0;
    when(questionService.deleteQuestion(exerciseId, questionIndex, null))
        .thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.deleteQuestion(exerciseId, questionIndex, null);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("When successful, return the exercise with questions swapped")
  void testSwapQuestions() {
    // Arrange
    String exerciseId = "test-id";
    SwapQuestionsDTO dto = new SwapQuestionsDTO(0, 1);
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(questionService.swapQuestions(exerciseId, dto.first(), dto.second()))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.swapQuestions(exerciseId, dto);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

  @Test
  @DisplayName("When swapping questions fails, swapQuestions should return Not Found")
  void testSwapQuestionsFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    SwapQuestionsDTO dto = new SwapQuestionsDTO(0, 1);
    when(questionService.swapQuestions(exerciseId, dto.first(), dto.second()))
        .thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.swapQuestions(exerciseId, dto);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("When successful, return the exercise with title changed")
  void testChangeTitle() {
    // Arrange
    String exerciseId = "test-id";
    String newTitle = "new-title";
    Exercise exercise = new Exercise(newTitle, "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.changeTitle(exerciseId, newTitle)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.changeName(exerciseId, newTitle);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(newTitle, response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

  @Test
  @DisplayName("When changing title fails, changeName should return Not Found")
  void testChangeTitleFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    String newTitle = "new-title";
    when(exerciseService.changeTitle(exerciseId, newTitle)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.changeName(exerciseId, newTitle);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("When successful, return the exercise with description changed")
  void testChangeDescription() {
    // Arrange
    String exerciseId = "test-id";
    String newDescription = "new-description";
    Exercise exercise = new Exercise("test-title", newDescription);
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.changeDescription(exerciseId, newDescription))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.changeDescription(exerciseId, newDescription);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(newDescription, response.getBody().getDescription());
  }

  @Test
  @DisplayName("When changing description fails, changeDescription should return Not Found")
  void testChangeDescriptionFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    String newDescription = "new-description";
    when(exerciseService.changeDescription(exerciseId, newDescription))
        .thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.changeDescription(exerciseId, newDescription);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  @DisplayName("When successful, return the exercise with common text set")
  void testSetCommonText() {
    // Arrange
    String exerciseId = "test-id";
    int questionIndex = 0;
    String commonText = "Common text for all variants";
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(questionService.setCommonText(exerciseId, questionIndex, commonText))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.setCommonText(exerciseId, questionIndex, commonText);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
    verify(questionService).setCommonText(exerciseId, questionIndex, commonText);
  }

  @Test
  @DisplayName("When setting common text fails, setCommonText should return Not Found")
  void testSetCommonTextFailure() {
    // Arrange
    String exerciseId = "non-existent-id";
    int questionIndex = 0;
    String commonText = "Common text for all variants";
    when(questionService.setCommonText(exerciseId, questionIndex, commonText))
        .thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.setCommonText(exerciseId, questionIndex, commonText);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
    verify(questionService).setCommonText(exerciseId, questionIndex, commonText);
  }

  @Test
  @DisplayName("Should change exercise time successfully")
  void testChangeTime() {
    String eid = "exercise-id";
    Instant start = Instant.now();
    Instant end = Instant.now().plusSeconds(3600);
    Exercise exercise = new Exercise("title", "desc");
    when(exerciseService.changeTime(eid, start, end)).thenReturn(Optional.of(exercise));
    ResponseEntity<ExerciseDTO> response = exerciseController.changeTime(eid, start, end);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
  }

  @Test
  @DisplayName("Should return NOT_FOUND when changing time for non-existent exercise")
  void testChangeTimeNotFound() {
    String eid = "exercise-id";
    Instant start = Instant.now();
    Instant end = Instant.now().plusSeconds(3600);
    when(exerciseService.changeTime(eid, start, end)).thenReturn(Optional.empty());
    ResponseEntity<ExerciseDTO> response = exerciseController.changeTime(eid, start, end);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }
}
