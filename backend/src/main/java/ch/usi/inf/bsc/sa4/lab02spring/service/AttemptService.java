package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.CheckedAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** A service class to support attempt management. */
@Service
public class AttemptService {

  /** Logger for logging messages and errors. */
  private static final Logger LOGGER = LoggerFactory.getLogger(AttemptService.class);

  /** Constant representing 100 for percentage calculations */
  private static final int PERCENTAGE = 100;

  /** Repository for managing attempt data persistence operations. */
  private final AttemptRepository attemptRepository;

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /** Service for managing user-related operations. */
  private final UserService userService;

  /** Service for managing AI-related operations. */
  private final AIService aiService;

  /**
   * Constructs a new AttemptService with the specified repositories and user service.
   *
   * @param attemptRepository the repository for managing attempt data persistence operations
   * @param exerciseRepository the repository for managing exercise data persistence operations
   * @param userService the service for managing user-related operations
   */
  @Autowired
  public AttemptService(
      AttemptRepository attemptRepository,
      ExerciseRepository exerciseRepository,
      UserService userService,
      AIService aiService) {
    this.attemptRepository = attemptRepository;
    this.exerciseRepository = exerciseRepository;
    this.userService = userService;
    this.aiService = aiService;
  }

  /**
   * If createAttemptDTO data is valid, creates a new attempt and persists it in the DB.
   *
   * @param createAttemptDTO the data to create a new attempt.
   * @return optional with the newly created attempt if data was valid, empty optional otherwise.
   * @spec.requires <code>createAttemptDTO != null</code>
   */
  public Optional<Attempt> createAttempt(CreateAttemptDTO createAttemptDTO) {
    if (createAttemptDTO.answers() == null
        || createAttemptDTO.answers().isEmpty()
        || createAttemptDTO.variantsAnswered() == null
        || createAttemptDTO.variantsAnswered().isEmpty()) {
      return Optional.empty();
    }

    final Attempt newAttempt =
        new Attempt(
            createAttemptDTO.userid(),
            createAttemptDTO.exerciseid(),
            createAttemptDTO.answers(),
            createAttemptDTO.variantsAnswered());

    final Optional<Exercise> exerciseOpt =
        exerciseRepository.findById(createAttemptDTO.exerciseid());
    final Optional<User> userOpt = userService.getById(createAttemptDTO.userid());

    if (exerciseOpt.isPresent()
        && userOpt.isPresent()
        && !exerciseOpt.get().isDraft()
        && exerciseOpt.get().isAvailable(LocalDateTime.now())) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidAttempt(newAttempt)) {
        final boolean status = exercise.checkAttempt(newAttempt);
        newAttempt.setSuccessful(status);
        return Optional.of(this.attemptRepository.save(newAttempt));
      }
    }
    return Optional.empty();
  }

  /**
   * Updates the checked answers of an attempt based on the exercise's correct answers.
   *
   * @param attempt the attempt to update
   * @spec.requires <code>attempt != null</code>
   */
  public void updateCheckedAnswers(Attempt attempt) {
    final List<CheckedAnswer> checkedAnswers = attempt.getCheckedAnswers();
    final List<Answer> answers = attempt.getAnswers();
    final List<Integer> variantsAnswered = attempt.getVariantsAnswered();
    final Optional<Exercise> exerciseOpt = exerciseRepository.findById(attempt.getExerciseid());

    if (exerciseOpt.isPresent()) {
      final Exercise exercise = exerciseOpt.get();

      final List<AbstractQuestion> questions = exercise.getVariants(variantsAnswered);

      for (int i = 0; i < checkedAnswers.size(); i++) {
        if (questions.get(i).getQuestionType() == QuestionType.SHORT_ANSWER) {
          checkedAnswers.set(
              i,
              isCorrectShortAnswer(
                  answers.get(i).value().toString(),
                  (String) questions.get(i).getCorrectAnswerValue(),
                  questions.get(i).getText()));
          LOGGER.info(
              "Checking short answer: answerValue={}, correctAnswerValue={}, questionText={}",
              answers.get(i).value(),
              questions.get(i).getCorrectAnswerValue(),
              questions.get(i).getText());
        }
      }
      attempt.setCheckedAnswers(checkedAnswers);

      int correctAnswersCount = 0;
      for (final CheckedAnswer checkedAnswer : checkedAnswers) {
        if (checkedAnswer.isCorrect()) {
          correctAnswersCount++;
        }
      }

      attempt.setSuccessful(
          exerciseOpt.get().determineStatus(correctAnswersCount, checkedAnswers.size()));

      this.attemptRepository.save(attempt);
      LOGGER.info("Updated checked answers: {}", checkedAnswers);
    }
  }

  /**
   * Checks if the short answer is correct using AI.
   *
   * @param answer the student's answer
   * @param correctAnswer the correct answer
   * @param questionText the question text
   * @return a CheckedAnswer object containing the result and thought process
   */
  public CheckedAnswer isCorrectShortAnswer(
      String answer, String correctAnswer, String questionText) {

    final int RESPONSE_PARTS_LIMIT = 2;

    final String prompt =
        """
                    Analyze the following information and respond ONLY with %n
                    'true.thought process' or 'false. thought process' (lowercase, no punctuation):%n
                    1. Student answer: "%s"%n
                    2. Correct answer: "%s"%n
                    3. Question context: "%s"%n
                    Rules for evaluation:%n
                    - Respond 'true. thought process' ONLY IF:%n
                      a) The student answer matches at least 60%% of the correct answer%n
                      b) The answer is related to the question text%n
                      c) The answer is brief and concise%n
                    - Respond 'false. thought process' if any of the above conditions are not met%n
                    - Provide a brief explanation of your reasoning as the 'thought process'%n
                    - Ignore minor spelling errors if the meaning is clear%n
                    - Consider synonyms or closely related terms as matches when appropriate%n
                    - Just check for the parameters mentioned above%n
                    """
            .formatted(answer, correctAnswer, questionText);

    final String response = aiService.questionAnswer(prompt);
    LOGGER.info("AI response: {}", response);
    LOGGER.info("Comparison: {}", "true".equals(response));

    final String[] parts = response.strip().split("\\.", RESPONSE_PARTS_LIMIT);
    final boolean isCorrect = "true".equals(parts[0].toLowerCase(Locale.US));
    final String thoughtProcess;
    if (parts.length > 1) {
      thoughtProcess = parts[1].trim();
    } else {
      thoughtProcess = "";
    }

    return new CheckedAnswer(isCorrect, thoughtProcess);
  }

  /**
   * Updates ShortAnswer's correctness. For the teacher to be able to override the AI's judgment.
   *
   * @param attempt the attempt to update
   * @param index the index of the answer to update
   * @param correctness the new correctness value
   * @throws IllegalArgumentException if attempt is null
   */
  public void updateShortAnswerCorrectness(Attempt attempt, int index, boolean correctness) {
    if (attempt == null) {
      throw new IllegalArgumentException("Attempt cannot be null");
    }

    if (attempt.getCheckedAnswers() == null || attempt.getCheckedAnswers().isEmpty()) {
      throw new IllegalStateException("Attempt has no checked answers");
    }

    try {
      attempt.setCheckedAnswer(index, correctness);
      final Optional<Exercise> exercise = exerciseRepository.findById(attempt.getExerciseid());
      if (exercise.isEmpty()) {
        throw new IllegalArgumentException(
            "Exercise not found for attempt: " + attempt.getAttemptid());
      } else {
        attempt.setSuccessful(
            exercise
                .get()
                .determineStatus(
                    (int)
                        attempt.getCheckedAnswers().stream()
                            .filter(CheckedAnswer::isCorrect)
                            .count(),
                    attempt.getCheckedAnswers().size() - 1));
      }

      attemptRepository.save(attempt);
    } catch (IndexOutOfBoundsException e) {
      throw new IllegalArgumentException("Invalid answer index: " + index);
    }
  }

  /**
   * Looks for an attempt by its id.
   *
   * @param attemptid the ID of the attempt to find
   * @return an optional which contains the user with the given id if it exists, otherwise an empty
   *     optional.
   * @spec.requires <code>attemptId != null</code>
   */
  public Optional<Attempt> getByAttemptId(String attemptid) {
    return attemptRepository.findById(attemptid);
  }

  /**
   * Retrieves all attempts submitted by a specific user.
   *
   * @param userid the ID of the user
   * @return list of attempts by the user
   */
  public List<Attempt> getByUserId(String userid) {
    return attemptRepository.findByUseridContaining(userid);
  }

  /**
   * Retrieves all attempts for a specific exercise.
   *
   * @param exerciseid the ID of the exercise
   * @return list of attempts for the exercise
   */
  public List<Attempt> getAttemptsByExerciseId(String exerciseid) {
    return attemptRepository.findByExerciseidContaining(exerciseid);
  }

  /**
   * Retrieves all attempts for a specific exercise and counts the number of correct attempts.
   *
   * @param eid the ID of the exercise
   * @return the number of correct attempts for the exercise
   */
  public Integer getAllCorrectAttemptsPerExercise(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
    int correctAttempts = 0;
    for (final Attempt attempt : attempts) {
      if (attempt.isSuccessful()) {
        correctAttempts++;
      }
    }
    return correctAttempts;
  }

  /**
   * Retrieves the checked answers for all attempts of a specific exercise.
   *
   * @param eid the ID of the exercise
   * @return a list of lists containing checked answers for each attempt
   */
  public List<List<CheckedAnswer>> getListCheckedAnswers(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);

    final List<List<CheckedAnswer>> listCheckedAnswers = new ArrayList<>();

    for (final Attempt attempt : attempts) {
      listCheckedAnswers.add(attempt.getCheckedAnswers());
    }
    return listCheckedAnswers;
  }

  /**
   * Retrieves the IDs of students who successfully solved a specific exercise.
   *
   * @param eid the ID of the exercise
   * @return a set of user IDs of students who solved the exercise
   */
  public Set<String> getUidsOfSolvedStudents(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
    final Set<String> uids = new LinkedHashSet<>();
    for (final Attempt attempt : attempts) {
      if (attempt.isSuccessful()) {
        uids.add(attempt.getUserid());
      }
    }
    return uids;
  }

  /**
   * Retrieves the IDs of all users who attempted a specific exercise.
   *
   * @param eid the ID of the exercise
   * @return a set of user IDs of students who attempted the exercise
   */
  public Set<String> getAllUserThatAttempted(String eid) {
    final List<Attempt> allAttempts = attemptRepository.findByExerciseidContaining(eid);
    final Set<String> uids = new HashSet<>();

    for (final Attempt attempt : allAttempts) {
      uids.add(attempt.getUserid());
    }

    return uids;
  }

  /**
   * Calculates the average grade for a specific exercise based on all attempts.
   *
   * @param eid the ID of the exercise
   * @return the average grade for the exercise
   */
  public double getAverageGrade(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
    double totalGrade = 0.0;
    for (final Attempt attempt : attempts) {
      final List<CheckedAnswer> answers = attempt.getCheckedAnswers();
      final long falseCount = answers.stream().filter(CheckedAnswer::isCorrect).count();
      final long trueCount = answers.size() - falseCount;

      totalGrade += (double) trueCount / answers.size() * PERCENTAGE;
    }

    return totalGrade / attempts.size();
  }

  /**
   * Retrieves the names of users who successfully solved a specific exercise.
   *
   * @param uid the set of user IDs
   * @return a list of names of users who successfully solved the exercise
   */
  public List<String> getUserNamesPassed(Iterable<String> uid) {
    if (uid == null || !uid.iterator().hasNext()) {
      return new ArrayList<>();
    }

    final List<User> users = userService.getAllUsers();
    final List<String> names = new ArrayList<>();
    int iter = 0;
    for (final String id : uid) {
      for (final User user : users) {
        if (user.getId().equals(id)) {
          names.add(iter, user.getName());
          iter++;
          break;
        }
      }
    }

    return names;
  }

  /**
   * Retrieves all attempts by a specific user on a specific exercise.
   *
   * @param userid the ID of the user
   * @param exerciseid the ID of the exercise
   * @return list of matching attempts
   */
  public List<Attempt> getAttemptsByUserIdAndExerciseId(String userid, String exerciseid) {
    return attemptRepository.findByUseridAndExerciseid(userid, exerciseid);
  }

  /**
   * Returns all existing attempts.
   *
   * @return a list of all existing attempts.
   */
  public List<Attempt> getAllAttempts() {
    return this.attemptRepository.findAll();
  }

  /**
   * Deletes all attempts of a given exercise.
   *
   * @param exerciseId the id of the exercise
   */
  public void deleteAttemptsOfExercise(String exerciseId) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(exerciseId);
    for (final Attempt attempt : attempts) {
      attemptRepository.delete(attempt);
    }
  }
}
