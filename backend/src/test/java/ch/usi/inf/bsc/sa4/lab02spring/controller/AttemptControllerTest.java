package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class AttemptControllerTest {

  @Mock private AttemptService attemptService;
  @Mock private StatisticService statisticService;

  @InjectMocks private AttemptController attemptController;

  @Test
  @DisplayName("getAttempt returns 200 OK when found")
  void testGetAttempt_found() {
    Attempt attempt = new Attempt("user1", "ex1", List.of(), List.of());
    when(attemptService.getByAttemptId("a1")).thenReturn(Optional.of(attempt));

    ResponseEntity<AttemptDTO> response = attemptController.getAttempt("a1");

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("user1", response.getBody().userid());
  }

  @Test
  @DisplayName("getAttempt returns 404 when not found")
  void testGetAttempt_notFound() {
    when(attemptService.getByAttemptId("a1")).thenReturn(Optional.empty());

    ResponseEntity<AttemptDTO> response = attemptController.getAttempt("a1");

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  @DisplayName("getAttempts by user ID returns list of DTOs")
  void testGetAttemptsByUserId_returnsDTOs() {
    Attempt attempt = new Attempt("user1", "ex1", List.of(), List.of());
    when(attemptService.getByUserId("user1")).thenReturn(List.of(attempt));

    List<AttemptDTO> result = attemptController.getAttempts("user1");

    assertEquals(1, result.size());
    assertEquals("user1", result.getFirst().userid());
  }

  @Test
  @DisplayName("getStuAttempts returns all attempts")
  void testGetStuAttempts_returnsAllDTOs() {
    Attempt a1 = new Attempt("user1", "ex1", List.of(), List.of());
    Attempt a2 = new Attempt("user2", "ex2", List.of(), List.of());
    when(attemptService.getAllAttempts()).thenReturn(List.of(a1, a2));

    List<AttemptDTO> result = attemptController.getStuAttempts();

    assertEquals(2, result.size());
    assertEquals("user1", result.get(0).userid());
    assertEquals("user2", result.get(1).userid());
  }

  @Test
  @DisplayName("createAttempt returns 200 OK when successful")
  void testCreateAttempt_success() {
    CreateAttemptDTO dto =
        new CreateAttemptDTO(
            "user1", "ex1", List.of(new AnswerDTO<>(true, QuestionType.TRUE_FALSE)), List.of(0));
    Attempt saved = new Attempt("user1", "ex1", List.of(), List.of());

    when(attemptService.createAttempt(dto)).thenReturn(Optional.of(saved));

    ResponseEntity<AttemptDTO> response = attemptController.createAttempt(dto);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("user1", response.getBody().userid());

    verify(statisticService).updateStatistics("user1");
    verify(statisticService).updateExerciseStatistics("ex1");
  }

  @Test
  @DisplayName("createAttempt returns 404 when creation fails")
  void testCreateAttempt_invalid_returnsNotFound() {
    CreateAttemptDTO dto =
        new CreateAttemptDTO(
            "user1", "ex1", List.of(new AnswerDTO<>(true, QuestionType.TRUE_FALSE)), List.of(0));
    when(attemptService.createAttempt(dto)).thenReturn(Optional.empty());

    ResponseEntity<AttemptDTO> response = attemptController.createAttempt(dto);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }
}
