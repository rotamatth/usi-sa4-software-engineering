package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AIFeedback;
import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** A service class to support attempt management. */
@Service
public class AttemptService {

  /** Constant representing 100 for percentage calculations */
  private static final int PERCENTAGE = 100;

  /** Repository for managing attempt data persistence operations. */
  private final AttemptRepository attemptRepository;

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /** Service for managing user-related operations. */
  private final UserService userService;

  /** Service for managing AI responses. */
  private final AIResponseService aiResponseService;

  /**
   * Constructs a new AttemptService with the specified repositories and user service.
   *
   * @param attemptRepository the repository for managing attempt data persistence operations
   * @param exerciseRepository the repository for managing exercise data persistence operations
   * @param userService the service for managing user-related operations
   * @param aiResponseService the service for managing AI responses
   */
  @Autowired
  public AttemptService(
      AttemptRepository attemptRepository,
      ExerciseRepository exerciseRepository,
      UserService userService,
      AIResponseService aiResponseService) {
    this.attemptRepository = attemptRepository;
    this.exerciseRepository = exerciseRepository;
    this.userService = userService;
    this.aiResponseService = aiResponseService;
  }

  /**
   * Generates AI feedback for an attempt based on the exercise and the user's answers.
   *
   * @param attempt the attempt to generate feedback for
   * @param exercise the exercise associated with the attempt
   */
  private void generateAIFeedbackForAttempt(Attempt attempt, Exercise exercise) {
    final List<AIResponse> responses = new ArrayList<>();
    final List<Boolean> checkedAnswers = attempt.getCheckedAnswers();
    final List<Answer> answers = attempt.getAnswers();

    for (int i = 0; i < checkedAnswers.size(); i++) {
      if (!Boolean.TRUE.equals(checkedAnswers.get(i))) {
        final String question = exercise.getQuestions().get(i).getText();
        final String answer = answers.get(i).toString();
        final String correctAnswer =
            exercise.getQuestions().get(i).getCorrectAnswerValue().toString();

        final String prompt =
            String.format(
                "Question: %s%nStudent's answer: %s%nCorrect answer: %s%n"
                    + "Please provide feedback on why this answer is incorrect and how to improve it.",
                question, answer, correctAnswer);

        final AIResponse aiResponse = aiResponseService.createAIResponse(prompt);
        responses.add(aiResponse);
      }
    }

    if (!responses.isEmpty()) {
      attempt.setAiFeedback(new AIFeedback(responses));
    }
  }

  /**
   * If createAttemptDTO data is valid, creates a new attempt and persists it in the DB.
   *
   * @param createAttemptDTO the data to create a new attempt.
   * @return optional with the newly created attempt if data was valid, empty optional otherwise.
   * @spec.requires <code>createAttemptDTO != null</code>
   */
  public Optional<Attempt> createAttempt(CreateAttemptDTO createAttemptDTO) {
    if (createAttemptDTO.answers() == null || createAttemptDTO.answers().isEmpty()) {
      return Optional.empty();
    }

    final Attempt newAttempt =
        new Attempt(
            createAttemptDTO.userid(), createAttemptDTO.exerciseid(), createAttemptDTO.answers());

    final Optional<Exercise> exerciseOpt =
        exerciseRepository.findById(createAttemptDTO.exerciseid());
    final Optional<User> userOpt = userService.getById(createAttemptDTO.userid());

    if (exerciseOpt.isPresent() && userOpt.isPresent() && !exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidAttempt(newAttempt)) {
        final boolean status = exercise.checkAttempt(newAttempt);
        newAttempt.setSuccessful(status);

        if (!status) {
          generateAIFeedbackForAttempt(newAttempt, exercise);
        }

        return Optional.of(this.attemptRepository.save(newAttempt));
      }
    }
    return Optional.empty();
  }

  /**
   * Looks for an attempt by its id.
   *
   * @param attemptid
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
  public List<List<Boolean>> getListCheckedAnswers(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);

    final List<List<Boolean>> listCheckedAnswers = new ArrayList<>();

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
      final List<Boolean> answers = attempt.getCheckedAnswers();
      final long falseCount = answers.stream().filter(e -> e.equals(false)).count();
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
    final List<User> users = userService.getAllUsers();

    final List<String> names = new ArrayList<>();

    int iter = 0;
    for (final String id : uid) {
      for (final User user : users) {
        if (user.getId().equals(id)) {
          names.add(iter, user.getName());
          break;
        }
      }
      iter++;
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
