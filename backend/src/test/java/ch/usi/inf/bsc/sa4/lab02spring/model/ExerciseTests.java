package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Exercise Model Tests")
class ExerciseTests {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {
        private Exercise exercise;
        private List<Question> questions;

        @BeforeEach
        void setUp() {
            questions = new ArrayList<>();
            questions.add(new TrueFalseQuestion("Is Java a programming language?", true));
            Set<String> correctAnswers = new HashSet<>();
            correctAnswers.add("Paris");
            questions.add(new ShortQuestion("What is the capital of France?", correctAnswers));
            exercise = new Exercise("Test Exercise", "Test Description", "test-icon", questions);
        }

        @Test
        @DisplayName("Should create exercise with provided parameters")
        void testConstructor() {
            assertNotNull(exercise);
            assertEquals("Test Exercise", exercise.getTitle());
            assertEquals("Test Description", exercise.getDescription());
            assertEquals("test-icon", exercise.getIcon());
            assertEquals(2, exercise.numOfQuestions());
            assertTrue(exercise.isDraft());
        }

        @Test
        @DisplayName("Should create empty exercise with default values")
        void testEmptyConstructor() {
            Exercise emptyExercise = new Exercise();
            assertNotNull(emptyExercise);
            assertEquals("New exercise", emptyExercise.getTitle());
            assertEquals("", emptyExercise.getDescription());
            assertEquals("", emptyExercise.getIcon());
            assertEquals(0, emptyExercise.numOfQuestions());
            assertTrue(emptyExercise.isDraft());
        }
    }

    @Nested
    @DisplayName("Attempt correction and validation tests")
    class AttemptTests {
        private Exercise exercise;
        private List<Question> questions;

        @BeforeEach
        void setUp() {
            questions = new ArrayList<>();
            questions.add(new TrueFalseQuestion("Is Java a programming language?", true));
            Set<String> correctAnswers = new HashSet<>();
            correctAnswers.add("Paris");
            questions.add(new ShortQuestion("What is the capital of France?", correctAnswers));
            exercise = new Exercise("Test Exercise", "Test Description", "test-icon", questions);
        }

        @Test
        @DisplayName("Should validate and check correct attempt")
        void testCheckAttempt() {
            List<Answer> answers = new ArrayList<>();
            answers.add(new TrueFalseAnswer(true));
            answers.add(new ShortAnswer("Paris"));
            Attempt attempt = new Attempt("test-user", exercise.getId(), answers.stream().map(Answer::getAnswerDTO).toList());

            assertTrue(exercise.isValidAttempt(attempt));
            assertTrue(exercise.checkAttempt(attempt));
        }

        @Test
        @DisplayName("Should validate but reject incorrect attempt")
        void testInvalidAttempt() {
            List<Answer> answers = new ArrayList<>();
            answers.add(new TrueFalseAnswer(false));
            answers.add(new ShortAnswer("London"));
            Attempt attempt = new Attempt("test-user", exercise.getId(), answers.stream().map(Answer::getAnswerDTO).toList());

            assertTrue(exercise.isValidAttempt(attempt));
            assertFalse(exercise.checkAttempt(attempt));
        }
    }

    @Nested
    @DisplayName("Question Management Tests")
    class QuestionManagementTests {
        private Exercise exercise;
        private List<Question> questions;

        @BeforeEach
        void setUp() {
            questions = new ArrayList<>();
            questions.add(new TrueFalseQuestion("Is Java a programming language?", true));
            Set<String> correctAnswers = new HashSet<>();
            correctAnswers.add("Paris");
            questions.add(new ShortQuestion("What is the capital of France?", correctAnswers));
            exercise = new Exercise("Test Exercise", "Test Description", "test-icon", questions);
        }

        @Test
        @DisplayName("Should close draft mode")
        void testCloseDraftMode() {
            assertTrue(exercise.isDraft());
            exercise.closeDraftMode();
            assertFalse(exercise.isDraft());
        }

        @Test
        @DisplayName("Should swap questions at valid indices")
        void testSwapQuestions() {
            Question firstQuestion = exercise.getQuestions().get(0);
            Question secondQuestion = exercise.getQuestions().get(1);

            exercise.swapQuestions(0, 1);

            assertEquals(secondQuestion, exercise.getQuestions().get(0));
            assertEquals(firstQuestion, exercise.getQuestions().get(1));
        }

        @Test
        @DisplayName("Should delete question at valid index")
        void testDeleteQuestion() {
            assertEquals(2, exercise.numOfQuestions());
            exercise.deleteQuestion(0);
            assertEquals(1, exercise.numOfQuestions());
            assertTrue(exercise.getQuestions().get(0) instanceof ShortQuestion);
        }

        @Test
        @DisplayName("Should validate question index")
        void testIsValidQuestionIndex() {
            assertTrue(exercise.isValidQuestionIndex(0));
            assertTrue(exercise.isValidQuestionIndex(1));
            assertFalse(exercise.isValidQuestionIndex(-1));
            assertFalse(exercise.isValidQuestionIndex(2));
        }
    }
}