package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.service.ExerciseService;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ExerciseControllerTest {

  @Mock private ExerciseService exerciseService;

  @Mock private AttemptService attemptService;

  @InjectMocks private ExerciseController exerciseController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  @DisplayName("GetExercise should return the exercise if it exists")
  void testgetExerciseExist() {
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
    assertEquals(exercise.isDraft(), response.getBody().getDraft());
  }

  @Test
  @DisplayName("When the exercise does not exist, getExercise should return Not Found")
  void testgetExerciseNotExist() {
    // Arrange
    String exerciseId = "non-existent-id";
    when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.getExercise(exerciseId);

    // Assert
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  @DisplayName(
      "Get a specific exercise and feedback should return the exercise and feedback when the exercise exists")
  void testgetSpecificExerciseWithFeedback() {
    // Arrange
    String exerciseId = "test-id";
    String userId = "user-id";
    Map<String, Object> expectedResult = new HashMap<>();
    Exercise exercise = new Exercise("test-title", "test-description");
    expectedResult.put("exercise", Optional.of(exercise));
    expectedResult.put("feedback", "Good job!");

    when(exerciseService.getSpecificExerciseWithFeedback(exerciseId, userId))
        .thenReturn(expectedResult);

    // Act
    ResponseEntity<Map<String, Object>> response =
        exerciseController.getExercise(exerciseId, userId);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertEquals(expectedResult, response.getBody());
  }

  @Test
  @DisplayName("When successful, return the exercise with the newly-created true-false question")
  void testcreateTrueFalseQuestion() {
    // Arrange
    String exerciseId = "test-id";
    CreateTrueFalseQuestionDTO dto = new CreateTrueFalseQuestionDTO("Test question", true);
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.addTrueFalseQuestion(exerciseId, dto)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createTrueFalseQuestion(exerciseId, dto);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
    assertEquals(expectedDTO.getQuestions(), response.getBody().getQuestions());
    assertEquals(expectedDTO.getDraft(), response.getBody().getDraft());
  }

  @Test
  @DisplayName("When successful, return the exercise with draft mode is false")
  void testcloseDraftMode() {
    // Arrange
    String exerciseId = "test-id";
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.closeDraftMode(exerciseId)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response = exerciseController.closeDraftMode(exerciseId);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
    assertEquals(expectedDTO.getQuestions(), response.getBody().getQuestions());
    assertEquals(expectedDTO.getDraft(), response.getBody().getDraft());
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
        new CreateShortAnswerQuestionDTO("Test question", Set.of("keyword1", "keyword2"));
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.addShortAnswerQuestion(exerciseId, dto)).thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.createShortAnswerQuestion(exerciseId, dto);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

//  @Test
//  @DisplayName("Get exercise stats should return a list of attempts")
//  void testGetExerciseStats() {
//    // Arrange
//    String exerciseId = "test-id";
//    Exercise exercise = new Exercise("test-title", "test-description");
//    when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.of(exercise));
//    List<Attempt> attempts =
//        Arrays.asList(
//            new Attempt("attempt1", "user1", exerciseId, new ArrayList<>(), "Good job!"),
//            new Attempt("attempt2", "user2", exerciseId, new ArrayList<>(), "Try again!"));
//    when(attemptService.getAttemptsByExerciseId(exerciseId)).thenReturn(attempts);
//
//    // Act
//    ResponseEntity<List<AttemptDTO>> response = exerciseController.getExerciseStats(exerciseId);
//
//    // Assert
//    assertTrue(response.getStatusCode().is2xxSuccessful());
//    assertNotNull(response.getBody());
//    assertEquals(2, response.getBody().size());
//  }

  @Test
  @DisplayName(
      "When successful, return the exercise with the newly-created multiple choice question")
  void testCreateMultipleChoiceQuestion() {
    // Arrange
    String exerciseId = "test-id";
    CreateMultipleChoiceQuestionDTO dto =
        new CreateMultipleChoiceQuestionDTO(
            "Test question", Arrays.asList("option1", "option2"), Set.of(0));
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.addMultipleChoiceQuestion(exerciseId, dto))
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
    when(exerciseService.deleteQuestion(exerciseId, questionIndex))
        .thenReturn(Optional.of(exercise));

    // Act
    ResponseEntity<ExerciseDTO> response =
        exerciseController.deleteQuestion(exerciseId, questionIndex);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(expectedDTO.getTitle(), response.getBody().getTitle());
    assertEquals(expectedDTO.getDescription(), response.getBody().getDescription());
  }

  @Test
  @DisplayName("When successful, return the exercise with questions swapped")
  void testSwapQuestions() {
    // Arrange
    String exerciseId = "test-id";
    SwapQuestionsDTO dto = new SwapQuestionsDTO(0, 1);
    Exercise exercise = new Exercise("test-title", "test-description");
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
    when(exerciseService.swapQuestions(exerciseId, dto.first(), dto.second()))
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
}
