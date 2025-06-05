package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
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
    Instant currentTime = Instant.now();

    assertTrue(exercise.isAvailable(currentTime));
  }

  @Test
  void testIsAvailableBeforeStartTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    Instant startTime = Instant.now().plus(Duration.ofHours(1));
    exercise.setStartTime(startTime);

    Instant currentTime = Instant.now();

    assertFalse(exercise.isAvailable(currentTime));
  }

  @Test
  void testIsAvailableAfterEndTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    Instant endTime = Instant.now().minus(Duration.ofHours(1));
    exercise.setEndTime(endTime);

    Instant currentTime = Instant.now();

    assertFalse(exercise.isAvailable(currentTime));
  }

  @Test
  void testIsAvailableWithinStartAndEndTime() {
    Exercise exercise = new Exercise("Test Title", "Test Description");
    Instant startTime = Instant.now().minus(Duration.ofHours(1));
    Instant endTime = Instant.now().plus(Duration.ofHours(1));
    exercise.setStartTime(startTime);
    exercise.setEndTime(endTime);

    Instant currentTime = Instant.now();

    assertTrue(exercise.isAvailable(currentTime));
  }

  @Nested
  @DisplayName("Additional Tests")
  class AdditionalTests {
    private Exercise exercise;

    @BeforeEach
    void setUp() {
      exercise = new Exercise("Test Exercise", "Test Description");
    }

    @Test
    @DisplayName("Should set default statistics")
    void testSetDefaultStatistics() {
      exercise.setDefaultStatistics();
      ExerciseStatistic stats = exercise.getStatistics();
      assertNotNull(stats);
      assertEquals(0, stats.totalStudent());
      assertEquals(0, stats.correctAttempt());
      assertEquals(0, stats.noStudentAttempted());
      assertEquals(0.0, stats.averageGrade());
      assertTrue(stats.studentNames().isEmpty());
      assertTrue(stats.studentUids().isEmpty());
    }

    @Test
    @DisplayName("Should get variants based on variantsAnswered")
    void testGetVariants() {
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
      List<Integer> variantsAnswered = List.of(0, 1);
      List<AbstractQuestion> variants = exercise.getVariants(variantsAnswered);
      assertEquals(2, variants.size());
      assertTrue(variants.get(0) instanceof TrueFalseQuestion);
      assertTrue(variants.get(1) instanceof ShortQuestion);
    }

    @Test
    @DisplayName("Should add a new question")
    void testAddQuestion() {
      int initialCount = exercise.numOfQuestions();
      AbstractQuestion newQuestion = new TrueFalseQuestion("Is testing important?", true);
      exercise.addQuestion(newQuestion);
      assertEquals(initialCount + 1, exercise.numOfQuestions());
      assertTrue(
          exercise.getQuestions().get(initialCount).getVariant(0) instanceof TrueFalseQuestion);
    }

    @Test
    @DisplayName("Should update exercise statistics")
    void testUpdateStats() {
      ExerciseStatistic newStats =
          new ExerciseStatistic(10, 5, 2, 0.5, new ArrayList<>(), new HashSet<>());
      exercise.updateStats(newStats);
      ExerciseStatistic updatedStats = exercise.getStatistics();
      assertEquals(10, updatedStats.totalStudent());
      assertEquals(5, updatedStats.correctAttempt());
      assertEquals(2, updatedStats.noStudentAttempted());
      assertEquals(0.5, updatedStats.averageGrade());
    }

    @Test
    @DisplayName("Should set common text for a question")
    void testSetCommonText() {
      VariableQuestion question = new VariableQuestion(new TrueFalseQuestion("Is Java fun?", true));
      exercise =
          new Exercise(
              "test_id",
              "test_topic_id",
              "Test Exercise",
              "Test Description",
              "test-icon",
              List.of(question),
              new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>()),
              true);
      String commonText = "Common text for all variants";
      exercise.setCommonText(0, commonText);
      assertEquals(commonText, exercise.getQuestions().get(0).getCommonText());
    }

    @Test
    @DisplayName("Should return Optional for start and end time")
    void testGetStartAndEndTime() {
      assertFalse(exercise.getStartTime().isPresent());
      assertFalse(exercise.getEndTime().isPresent());
      Instant startTime = Instant.now();
      Instant endTime = Instant.now().plus(Duration.ofHours(1));
      exercise.setStartTime(startTime);
      exercise.setEndTime(endTime);
      assertTrue(exercise.getStartTime().isPresent());
      assertTrue(exercise.getEndTime().isPresent());
      assertEquals(startTime, exercise.getStartTime().get());
      assertEquals(endTime, exercise.getEndTime().get());
    }

    @Test
    @DisplayName("Should handle invalid attempt with mismatched answer count")
    void testInvalidAttemptWithMismatchedAnswerCount() {
      List<Answer> answers = new ArrayList<>();
      answers.add(new TrueFalseAnswer(true));
      Attempt attempt =
          new Attempt(
              "test-user",
              exercise.getId(),
              answers.stream().map(Answer::getAnswerDTO).toList(),
              List.of(0));
      assertFalse(exercise.isValidAttempt(attempt));
    }

    @Test
    @DisplayName("Should handle invalid attempt with out of bounds variant index")
    void testInvalidAttemptWithOutOfBoundsVariantIndex() {
      VariableQuestion question = new VariableQuestion(new TrueFalseQuestion("Is Java fun?", true));
      exercise =
          new Exercise(
              "test_id",
              "test_topic_id",
              "Test Exercise",
              "Test Description",
              "test-icon",
              List.of(question),
              new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>()),
              true);
      List<Answer> answers = new ArrayList<>();
      answers.add(new TrueFalseAnswer(true));
      Attempt attempt =
          new Attempt(
              "test-user",
              exercise.getId(),
              answers.stream().map(Answer::getAnswerDTO).toList(),
              List.of(1));
      assertFalse(exercise.isValidAttempt(attempt));
    }

    @Test
    @DisplayName("Should handle checkAttempt with invalid attempt")
    void testCheckAttemptWithInvalidAttempt() {
      List<Answer> answers = new ArrayList<>();
      answers.add(new TrueFalseAnswer(true));
      Attempt attempt =
          new Attempt(
              "test-user",
              exercise.getId(),
              answers.stream().map(Answer::getAnswerDTO).toList(),
              List.of(0));
      assertFalse(exercise.checkAttempt(attempt));
    }
  }
}
