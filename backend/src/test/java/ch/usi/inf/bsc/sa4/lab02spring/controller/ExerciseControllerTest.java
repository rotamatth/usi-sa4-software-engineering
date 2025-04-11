package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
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
    ExerciseDTO expectedDTO = new ExerciseDTO(exercise);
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
}
