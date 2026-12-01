package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttemptService Tests")
class AttemptServiceTest {
  @Mock private AttemptRepository attemptRepository;
  @Mock private ExerciseRepository exerciseRepository;
  @Mock private UserService userService;
  @InjectMocks private AttemptService attemptService;

  @Test
  @DisplayName("createAttempt returns empty when answers null")
  void createAttempt_nullAnswers() {
    CreateAttemptDTO dto = new CreateAttemptDTO("u1", "e1", null, null);
    assertTrue(attemptService.createAttempt(dto).isEmpty());
  }

  @Test
  @DisplayName("createAttempt returns empty when answers empty")
  void createAttempt_emptyAnswers() {
    CreateAttemptDTO dto =
        new CreateAttemptDTO("u1", "e1", Collections.emptyList(), Collections.emptyList());
    assertTrue(attemptService.createAttempt(dto).isEmpty());
  }

  @Test
  @DisplayName("getAllCorrectAttemptsPerExercise counts only successful attempts")
  void getAllCorrectAttemptsPerExercise() {
    Attempt ok1 = mock(Attempt.class), ok2 = mock(Attempt.class), fail = mock(Attempt.class);
    when(ok1.isSuccessful()).thenReturn(true);
    when(ok2.isSuccessful()).thenReturn(true);
    when(fail.isSuccessful()).thenReturn(false);
    when(attemptRepository.findByExerciseidContaining("ex1")).thenReturn(List.of(ok1, fail, ok2));

    assertEquals(2, attemptService.getAllCorrectAttemptsPerExercise("ex1"));
  }

  @Test
  @DisplayName("deleteAttemptsOfExercise invokes delete for each found attempt")
  void deleteAttemptsOfExercise() {
    Attempt a1 = new Attempt("u1", "ex1", List.of(), List.of());
    Attempt a2 = new Attempt("u2", "ex1", List.of(), List.of());
    when(attemptRepository.findByExerciseidContaining("ex1")).thenReturn(List.of(a1, a2));

    attemptService.deleteAttemptsOfExercise("ex1");

    verify(attemptRepository).delete(a1);
    verify(attemptRepository).delete(a2);
  }

  @Test
  @DisplayName("createAttempt returns empty when exercise is draft")
  void createAttempt_exerciseDraft() {
    @SuppressWarnings("rawtypes")
    AnswerDTO answer = new AnswerDTO(true, QuestionType.TRUE_FALSE);
    CreateAttemptDTO dto = new CreateAttemptDTO("u1", "e1", List.of(answer), List.of(0));

    Exercise ex = mock(Exercise.class);
    when(ex.isDraft()).thenReturn(true);
    when(exerciseRepository.findById("e1")).thenReturn(Optional.of(ex));
    when(userService.getById("u1")).thenReturn(Optional.of(mock(User.class)));

    Optional<Attempt> result = attemptService.createAttempt(dto);

    assertTrue(result.isEmpty());
    verify(attemptRepository, never()).save(any());
  }

  @Test
  @DisplayName("createAttempt returns empty when attempt is invalid")
  void createAttempt_invalidAttempt() {
    @SuppressWarnings("rawtypes")
    AnswerDTO answer = new AnswerDTO(true, QuestionType.TRUE_FALSE);
    CreateAttemptDTO dto = new CreateAttemptDTO("u1", "e1", List.of(answer), List.of(0));

    Exercise ex = mock(Exercise.class);
    when(ex.isDraft()).thenReturn(false);
    when(ex.isAvailable(any())).thenReturn(true);
    when(ex.isValidAttempt(any(Attempt.class))).thenReturn(false);
    when(exerciseRepository.findById("e1")).thenReturn(Optional.of(ex));
    when(userService.getById("u1")).thenReturn(Optional.of(mock(User.class)));

    Optional<Attempt> result = attemptService.createAttempt(dto);

    assertTrue(result.isEmpty());
    verify(attemptRepository, never()).save(any());
  }

  @Test
  @DisplayName("createAttempt returns attempt when data is valid")
  void createAttempt_success() {
    @SuppressWarnings("rawtypes")
    AnswerDTO answer = new AnswerDTO(true, QuestionType.TRUE_FALSE);
    CreateAttemptDTO dto = new CreateAttemptDTO("u1", "e1", List.of(answer), List.of(0));

    Exercise ex = mock(Exercise.class);
    when(ex.isDraft()).thenReturn(false);
    when(ex.isAvailable(any())).thenReturn(true);
    when(ex.isValidAttempt(any(Attempt.class))).thenReturn(true);
    when(ex.checkAttempt(any(Attempt.class))).thenReturn(true);
    when(exerciseRepository.findById("e1")).thenReturn(Optional.of(ex));
    when(userService.getById("u1")).thenReturn(Optional.of(mock(User.class)));
    when(attemptRepository.save(any(Attempt.class))).thenAnswer(inv -> inv.getArgument(0));

    Optional<Attempt> result = attemptService.createAttempt(dto);

    assertTrue(result.isPresent());
    Attempt saved = result.get();
    assertTrue(saved.isSuccessful());
    verify(attemptRepository).save(any(Attempt.class));
  }

  @Test
  @DisplayName("getAttemptsByExerciseId returns attempts when found")
  void getAttemptsByExerciseId_found() {
    Attempt attempt = new Attempt("u1", "e1", List.of(), List.of());
    when(attemptRepository.findByExerciseidContaining("e1")).thenReturn(List.of(attempt));

    List<Attempt> result = attemptService.getAttemptsByExerciseId("e1");

    assertEquals(1, result.size());
    assertEquals("e1", result.get(0).getExerciseid());
  }

  @Test
  @DisplayName("getAttemptsByExerciseId returns empty list when none found")
  void getAttemptsByExerciseId_empty() {
    when(attemptRepository.findByExerciseidContaining("e1")).thenReturn(List.of());

    List<Attempt> result = attemptService.getAttemptsByExerciseId("e1");

    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("updateCheckedAnswers does nothing when exercise not found")
  void updateCheckedAnswers_exerciseNotFound() {
    Attempt attempt = new Attempt("u1", "e1", List.of(), List.of());
    when(exerciseRepository.findById("e1")).thenReturn(Optional.empty());

    attemptService.updateCheckedAnswers(attempt);

    verify(attemptRepository, never()).save(any());
  }

  @Test
  @DisplayName("updateCheckedAnswers handles non-short answer questions")
  void updateCheckedAnswers_nonShortAnswer() {
    Attempt attempt = new Attempt("u1", "e1", List.of(), List.of());
    Exercise exercise = mock(Exercise.class);
    when(exerciseRepository.findById("e1")).thenReturn(Optional.of(exercise));
    when(exercise.getVariants(anyList())).thenReturn(List.of());
    when(exercise.determineStatus(anyInt(), anyInt())).thenReturn(true);

    attemptService.updateCheckedAnswers(attempt);

    verify(attemptRepository).save(attempt);
    assertTrue(attempt.isSuccessful());
  }
}
