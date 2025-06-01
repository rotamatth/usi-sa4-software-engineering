package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;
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
    private List<VariableQuestion> questions;
    Locale locale;

    @BeforeEach
    void setUp() {
      locale = Locale.US;
      questions = new ArrayList<>();
      questions.add(
          new VariableQuestion(new TrueFalseQuestion("Is Java a programming language?", true)));
      questions.add(
          new VariableQuestion(new ShortQuestion("What is the capital of France?", "Paris")));
      exercise =
          new Exercise(
              "id",
              "topicId",
              "title",
              "description",
              "",
              questions,
              new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>()),
              true);
    }

    @Test
    @DisplayName("Should create exercise with provided parameters")
    void testConstructor() {
      assertNotNull(exercise);
      assertEquals("title", exercise.getTitle());
      assertEquals("description", exercise.getDescription());
      assertEquals("", exercise.getIcon());
      assertEquals(2, exercise.numOfQuestions());
      assertTrue(exercise.isDraft());
    }

    @Test
    @DisplayName("Should create empty exercise with default values")
    void testEmptyConstructor() {
      Exercise emptyExercise = new Exercise("test-title", "test-description");
      assertNotNull(emptyExercise);
      assertEquals("test-title", emptyExercise.getTitle());
      assertEquals("test-description", emptyExercise.getDescription());
      assertEquals("", emptyExercise.getIcon());
      assertEquals(0, emptyExercise.numOfQuestions());
      assertTrue(emptyExercise.isDraft());
    }
  }

  @Nested
  @DisplayName("Attempt correction and validation tests")
  class AttemptTests {
    private Exercise exercise;
    private List<AbstractQuestion> questions;

    @BeforeEach
    void setUp() {
      questions = new ArrayList<>();
      questions.add(new TrueFalseQuestion("Is Java a programming language?", true));
      questions.add(new ShortQuestion("What is the capital of France?", "Paris"));
      exercise =
          new Exercise(
              "Test Exercise",
              "Test Description",
              "test-icon",
              questions,
              new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>()));
    }

    @Test
    @DisplayName("Should validate and check correct attempt")
    void testCheckAttempt() {
      List<Answer> answers = new ArrayList<>();
      answers.add(new TrueFalseAnswer(true));
      answers.add(new ShortAnswer("Paris", Locale.US));
      Attempt attempt =
          new Attempt(
              "test-user",
              exercise.getId(),
              answers.stream().map(Answer::getAnswerDTO).toList(),
              answers.stream().map(a -> 0).toList());

      assertTrue(exercise.isValidAttempt(attempt));
    }

    @Test
    @DisplayName("Should validate but reject incorrect attempt")
    void testInvalidAttempt() {
      List<Answer> answers = new ArrayList<>();
      answers.add(new TrueFalseAnswer(false));
      answers.add(new ShortAnswer("London", Locale.US));
      Attempt attempt =
          new Attempt(
              "test-user",
              exercise.getId(),
              answers.stream().map(Answer::getAnswerDTO).toList(),
              answers.stream().map(a -> 0).toList());

      assertTrue(exercise.isValidAttempt(attempt));
    }
  }

  @Nested
  @DisplayName("Question Management Tests")
  class QuestionManagementTests {
    private Exercise exercise;
    private List<AbstractQuestion> questions;

    @BeforeEach
    void setUp() {
      questions = new ArrayList<>();
      questions.add(new TrueFalseQuestion("Is Java a programming language?", true));
      questions.add(new ShortQuestion("What is the capital of France?", "Paris"));
      exercise =
          new Exercise(
              "Test Exercise",
              "Test Description",
              "test-icon",
              questions,
              new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>()));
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
      VariableQuestion firstQuestion = exercise.getQuestions().get(0);
      VariableQuestion secondQuestion = exercise.getQuestions().get(1);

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
      assertTrue(exercise.getQuestions().get(0).getVariant(0) instanceof ShortQuestion);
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

  @Test
  @DisplayName("Should update exercise title and description")
  void testUpdateExerciseDetails() {
    Exercise exercise = new Exercise("Original Title", "Original Description");
    exercise.setTitle("Updated Title");
    exercise.setDescription("Updated Description");

    assertEquals("Updated Title", exercise.getTitle());
    assertEquals("Updated Description", exercise.getDescription());
  }

  @Nested
  @DisplayName("Status Determination Tests")
  class StatusDeterminationTests {
    private Exercise exercise;

    @BeforeEach
    void setUp() {
      exercise = new Exercise("Test Exercise", "Test Description");
    }

    @Test
    @DisplayName("Should return false when no correct answers")
    void testNoCorrectAnswers() {
      assertFalse(exercise.determineStatus(0, 5));
    }

    @Test
    @DisplayName("Should return true only when all answers are correct for single correct answer")
    void testSingleCorrectAnswer() {
      assertTrue(exercise.determineStatus(1, 1));
      assertFalse(exercise.determineStatus(1, 2));
    }

    @Test
    @DisplayName("Should return true when answers are close to total for two correct answers")
    void testTwoCorrectAnswers() {
      assertTrue(exercise.determineStatus(2, 3));
      assertTrue(exercise.determineStatus(2, 2));
      assertFalse(exercise.determineStatus(2, 4));
    }

    @Test
    @DisplayName("Should return true when more than half answers are correct")
    void testMoreThanHalfCorrect() {
      assertTrue(exercise.determineStatus(3, 5));
      assertTrue(exercise.determineStatus(4, 5));
      assertFalse(exercise.determineStatus(2, 5));
    }
  }

  @Nested
  @DisplayName("Variant Management Tests")
  class ExerciseVariantTest {

    private Exercise exercise;

    @BeforeEach
    void setUp() {
      VariableQuestion question1 =
          new VariableQuestion(new TrueFalseQuestion("Is Java fun?", true));
      VariableQuestion question2 =
          new VariableQuestion(new ShortQuestion("What is the capital of France?", "Paris"));

      question1.addVariant(new TrueFalseQuestion("Is Spring powerful?", true));
      question2.addVariant(new ShortQuestion("What is the capital of Germany?", "Berlin"));

      exercise =
          new Exercise(
              "test_id",
              "test_topic_id",
              "Test Exercise",
              "Test Description",
              "test-icon",
              List.of(question1, question2),
              new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>()),
              true);
    }

    @Test
    @DisplayName("Test canRemoveVariant method")
    void testCanRemoveVariant() {
      // Valid cases
      assertTrue(exercise.canRemoveVariant(0, 1));
      assertTrue(exercise.canRemoveVariant(1, 1));

      // Invalid cases
      assertFalse(exercise.canRemoveVariant(0, -1));
      assertFalse(exercise.canRemoveVariant(1, 2));
      assertFalse(exercise.canRemoveVariant(0, null));

      // Cannot remove the last variant
      exercise.removeVariant(0, 1);
      assertFalse(exercise.canRemoveVariant(0, 0));
    }

    @Test
    @DisplayName("Test removeVariant method")
    void testRemoveVariant() {
      // Valid removal
      assertTrue(exercise.removeVariant(0, 1));
      assertFalse(exercise.isValidVariantIndex(0, 1));

      // Invalid removal
      assertFalse(exercise.removeVariant(0, -1));
      assertFalse(exercise.removeVariant(1, 2));
      assertFalse(exercise.removeVariant(0, null));

      // Cannot remove the last variant
      exercise.removeVariant(1, 1);
      assertFalse(exercise.removeVariant(1, 0));
    }

    @Test
    @DisplayName("Test addVariant method")
    void testAddVariant() {
      // Initial state
      assertEquals(2, exercise.getQuestions().get(0).getVariantCount());
      assertEquals(2, exercise.getQuestions().get(1).getVariantCount());

      // Valid addition
      assertTrue(exercise.addVariant(new TrueFalseQuestion("Is Python fun?", false), 0));
      assertEquals(3, exercise.getQuestions().get(0).getVariantCount());

      // Invalid addition (wrong type)
      assertFalse(exercise.addVariant(new ShortQuestion("What is 2 + 2?", "4"), 0));
      assertEquals(3, exercise.getQuestions().get(0).getVariantCount());

      // Invalid addition (invalid question index)
      assertFalse(exercise.addVariant(new TrueFalseQuestion("Is JavaScript popular?", true), 5));
      assertEquals(3, exercise.getQuestions().get(0).getVariantCount());
    }

    @Test
    @DisplayName("Test isValidVariantIndex method")
    void testIsValidVariantIndex() {
      // Valid indices
      assertTrue(exercise.isValidVariantIndex(0, 0));
      assertTrue(exercise.isValidVariantIndex(1, 0));
      assertTrue(exercise.isValidVariantIndex(0, 1));
      assertTrue(exercise.isValidVariantIndex(1, 1));

      // Invalid indices
      assertFalse(exercise.isValidVariantIndex(0, -1));
      assertFalse(exercise.isValidVariantIndex(1, 2));
      assertFalse(exercise.isValidVariantIndex(2, 0));
      assertFalse(exercise.isValidVariantIndex(0, null));
    }
  }

  @Test
  void testIsAvailableWithNoStartOrEndTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    LocalDateTime currentTime = LocalDateTime.now();

    assertTrue(exercise.isAvailable(currentTime));
  }

  @Test
  void testIsAvailableBeforeStartTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    LocalDateTime startTime = LocalDateTime.now().plusHours(1);
    exercise.setStartTime(startTime);

    LocalDateTime currentTime = LocalDateTime.now();

    assertFalse(exercise.isAvailable(currentTime));
  }

  @Test
  void testIsAvailableAfterEndTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    LocalDateTime endTime = LocalDateTime.now().minusHours(1);
    exercise.setEndTime(endTime);

    LocalDateTime currentTime = LocalDateTime.now();

    assertFalse(exercise.isAvailable(currentTime));
  }

  @Test
  void testIsAvailableWithinStartAndEndTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    LocalDateTime startTime = LocalDateTime.now().minusHours(1);
    LocalDateTime endTime = LocalDateTime.now().plusHours(1);
    exercise.setStartTime(startTime);
    exercise.setEndTime(endTime);

    LocalDateTime currentTime = LocalDateTime.now();

    assertTrue(exercise.isAvailable(currentTime));
  }
}
