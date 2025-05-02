package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

@DisplayName("Attempt model tests")
class AttemptTests {

    @Test
    @DisplayName("should create attempt from DTO constructor")
    void shouldCreateAttemptFromDTO() {
        AnswerDTO<String> dto = new AnswerDTO<>("answer-value", QuestionType.TRUE_FALSE);

        Attempt a = new Attempt("user1", "ex1", List.of(dto));

        // then
        assertEquals("user1", a.getUserid());
        assertEquals("ex1", a.getExerciseid());
        assertFalse(a.isSuccessful(),   "new attempts default to unsuccessful");
        assertEquals("",    a.getFeedback(),    "feedback starts empty");
        assertEquals(1,     a.numOfAnswers());
        assertEquals(1,     a.getAnswersDTOs().size());
    }

    @Test
    @DisplayName("should set and retrieve success, feedback, and checked answers")
    void shouldSetFlagsAndFeedback() {
        Attempt a = new Attempt("u1", "ex1", List.of());

        a.setSuccessful(true);
        a.setFeedback("Well done!");
        a.setCheckedAnswers(List.of(true, false, true));

        assertTrue(a.isSuccessful());
        assertEquals("Well done!", a.getFeedback());
        assertEquals(List.of(true, false, true), a.getCheckedAnswers());
    }
}