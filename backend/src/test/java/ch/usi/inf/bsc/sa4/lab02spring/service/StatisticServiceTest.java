package ch.usi.inf.bsc.sa4.lab02spring.service;
import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;


@DisplayName("CreateTrueFalseQuestionDTO Tests")
class CreateTrueFalseQuestionDTOTest {

    @Test
    @DisplayName("Constructor and getters should return correct values")
    void testConstructorAndGetters() {
        String text = "Is Java platform-independent?";
        boolean correctAnswerValue = true;

        CreateTrueFalseQuestionDTO dto = new CreateTrueFalseQuestionDTO(text, correctAnswerValue);

        assertEquals(text, dto.text());
        assertEquals(correctAnswerValue, dto.correctAnswerValue());
    }
}


@DisplayName("CreateShortAnswerQuestionDTO Tests")
class CreateShortAnswerQuestionDTOTest {

    @Test
    @DisplayName("Constructor and getters should return correct values")
    void testConstructorAndGetters() {
        String text = "Define polymorphism";
        Set<String> keywords = Set.of("poly", "morph");

        CreateShortAnswerQuestionDTO dto = new CreateShortAnswerQuestionDTO(text, keywords);

        assertEquals(text, dto.text());
        assertEquals(keywords, dto.requiredKeywords());
    }
}



@DisplayName("CreateMultipleChoiceQuestionDTO Tests")
class CreateMultipleChoiceQuestionDTOTest {

    @Test
    @DisplayName("Constructor and getters should return correct values")
    void testConstructorAndGetters() {
        String text = "Choose all prime numbers";
        List<String> options = Arrays.asList("2", "3", "4", "5");
        Set<Integer> correctOptions = Set.of(0, 1, 3);

        CreateMultipleChoiceQuestionDTO dto =
            new CreateMultipleChoiceQuestionDTO(text, options, correctOptions);

        assertEquals(text, dto.text());
        assertEquals(options, dto.options());
        assertEquals(correctOptions, dto.correctOptions());
    }
}

@DisplayName("SwapQuestionsDTO Tests")
class SwapQuestionsDTOTest {

    @Test
    @DisplayName("Constructor and getters should return correct values")
    void testConstructorAndGetters() {
        Integer first = 2;
        Integer second = 5;

        SwapQuestionsDTO dto = new SwapQuestionsDTO(first, second);

        assertEquals(first, dto.first());
        assertEquals(second, dto.second());
    }
}

@DisplayName("CreateAttemptDTO Tests")
class CreateAttemptDTOTest {

    @Test
    @DisplayName("Constructor and getters should return correct values")
    void testConstructorAndGetters() {
        String userId = "user123";
        String exerciseId = "ex456";
        // Using raw type to match CreateAttemptDTO's definition
        @SuppressWarnings("rawtypes")
        List<AnswerDTO> answers = List.of();

        CreateAttemptDTO dto = new CreateAttemptDTO(userId, exerciseId, answers);

        assertEquals(userId, dto.userid());
        assertEquals(exerciseId, dto.exerciseid());
        assertEquals(answers, dto.answers());
    }}
@DisplayName("AttemptDTO Tests")
class AttemptDTOTest {

    @Test
    @DisplayName("Constructor from Attempt and getters should return correct values")
    void testConstructorAndGetters() {
        // Arrange
        Attempt attempt = new Attempt("u1", "e1", Collections.emptyList());
        attempt.setAttemptId("att123");
        attempt.setSuccessful(true);
        attempt.setFeedback("Good job!");
        attempt.setCheckedAnswers(Collections.emptyList());

        // Act
        AttemptDTO dto = new AttemptDTO(attempt);

        // Assert
        assertEquals("att123", dto.attemptid());
        assertEquals("u1", dto.userid());
        assertEquals("e1", dto.exerciseid());
        assertEquals(attempt.getAnswersDTOs(), dto.answers());
        assertTrue(dto.successful());
        assertEquals("Good job!", dto.feedback());
        assertEquals(attempt.getCheckedAnswers(), dto.checkedAnswers());
    }
}