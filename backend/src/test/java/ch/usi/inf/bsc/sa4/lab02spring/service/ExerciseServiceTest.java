package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Exercise Service Tests")
class ExerciseServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;

    @Mock
    private AttemptRepository attemptRepository;

    @InjectMocks
    private ExerciseService exerciseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Should return exercise when exercise exists")
    void testgetExerciseExist() {
        // Arrange
        String exerciseId = "test-id";
        Exercise exercise = new Exercise();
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
        Exercise exercise = new Exercise();
        Attempt attempt = new Attempt(userId, exerciseId, new ArrayList<>());
        attempt.setSuccessful(true);
        attempt.setFeedback("Good job!");

        when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
        when(attemptRepository.findByUseridContaining(userId)).thenReturn(List.of(attempt));

        // Act
        Map<String, Object> result = exerciseService.getSpecificExerciseWithFeedback(exerciseId, userId);

        // Assert
        assertEquals(Optional.of(exercise), result.get("exercise"));
        assertEquals("Good job!", result.get("feedback"));
    }

    @Test
    @DisplayName("Should return modified exercise when adding true/false question to draft exercise")
    void testaddTrueFalseQuestion() {
        // Arrange
        String exerciseId = "test-id";
        Exercise exercise = new Exercise();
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
        Exercise exercise = new Exercise();

        when(exerciseRepository.findById(exerciseId)).thenReturn(Optional.of(exercise));
        when(exerciseRepository.save(any(Exercise.class))).thenReturn(exercise);

        // Act
        Optional<Exercise> result = exerciseService.closeDraftMode(exerciseId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(exercise, result.get());
        verify(exerciseRepository).save(any(Exercise.class));
    }

}