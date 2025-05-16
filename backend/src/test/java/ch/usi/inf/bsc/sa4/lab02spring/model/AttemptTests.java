package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Attempt model tests")
class AttemptTests {

  @Test
  @DisplayName("should create attempt from DTO constructor")
  void shouldCreateAttemptFromDTO() {
    AnswerDTO<Boolean> dto = new AnswerDTO<>(true, QuestionType.TRUE_FALSE);
    Attempt a = new Attempt("user1", "ex1", List.of(dto), List.of(0));

    // then
    assertEquals("user1", a.getUserid());
    assertEquals("ex1", a.getExerciseid());
    assertFalse(a.isSuccessful(), "new attempts default to unsuccessful");
    assertEquals("", a.getFeedback(), "feedback starts empty");
    assertEquals(1, a.numOfAnswers());
    assertEquals(1, a.getAnswersDTOs().size());
  }

  @Test
  @DisplayName("should set and retrieve success, feedback, and checked answers")
  void shouldSetFlagsAndFeedback() {
    Attempt a = new Attempt("u1", "ex1", List.of(), List.of());

    a.setSuccessful(true);
    a.setFeedback("Well done!");
    List<CheckedAnswer> checkedAnswers =
        List.of(
            new CheckedAnswer(true, ""), new CheckedAnswer(false, ""), new CheckedAnswer(true, ""));
    a.setCheckedAnswers(checkedAnswers);

    assertTrue(a.isSuccessful());
    assertEquals("Well done!", a.getFeedback());
    assertEquals(checkedAnswers, a.getCheckedAnswers());
  }
}
