package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.TopicStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for calculating and updating user statistics such as number of
 * attempts, correct/incorrect exercises, and completion rate.
 */
@Service
public class StatisticService {

  /** Constant representing 100 for percentage calculations */
  private static final int PERCERNTAGE = 100;

  /** Repository for managing user data persistence */
  private final UserRepository userRepository;

  /** Service for managing exercise-related operations */
  private final ExerciseService exerciseService;

  /** Service for managing user-related operations */
  private final UserService userService;

  /** Service for managing attempt-related operations */
  private final AttemptService attemptService;

  /** Repository for managing exercise data persistence */
  private final ExerciseRepository exerciseRepository;

    /** Service for managing topic-related operations */
  private final TopicService topicService;

  /**
   * Constructs a new StatisticService with the specified dependencies.
   *
   * @param exerciseService the service for managing exercise-related operations
   * @param userService the service for managing user-related operations
   * @param attemptService the service for managing attempt-related operations
   * @param userRepository the repository for managing user data persistence
   * @param exerciseRepository the repository for managing exercise data persistence
   */
  @Autowired
  public StatisticService(
      ExerciseService exerciseService,
      UserService userService,
      AttemptService attemptService,
      UserRepository userRepository,
      ExerciseRepository exerciseRepository,
      TopicService topicService) {
    this.userRepository = userRepository;
    this.exerciseService = exerciseService;
    this.userService = userService;
    this.attemptService = attemptService;
    this.exerciseRepository = exerciseRepository;
    this.topicService = topicService;
  }

  /**
   * Updates the statistics for a user with the given ID. Computes total attempts, correct and
   * incorrect exercises, and completion rate.
   *
   * @param id the ID of the user whose statistics are to be updated
   * @return the updated User object if found, null otherwise
   */
  public User updateStatistics(String id) {
    final Optional<User> user = userService.getById(id);
    if (!user.isPresent()) {
      return null;
    }
    final User userObject = user.get();

    // Number of total attempts
    final int totalAttempts = attemptService.getByUserId(userObject.getId()).size();

    // Number correct Exercises
    final int correctExercises = exerciseService.getCompletedExercise(userObject.getId()).size();

    final int incorrectExercises = totalAttempts - correctExercises;
    final int totalExercisesAssigned = exerciseService.getAllExercises().size();
    // Total number of exercises assigned to the user (currently assumes all exercises apply)
    double completionRate = 0.0;
    if (totalExercisesAssigned > 0) {
      completionRate = ((double) correctExercises / totalExercisesAssigned * PERCERNTAGE);
    }

    userObject.updateStats(
        Statistics.newStats(
            totalAttempts,
            correctExercises,
            incorrectExercises,
            totalExercisesAssigned,
            completionRate));
    this.userRepository.save(userObject);
    return userObject;
  }

  /**
   * Updates the statistics for an exercise with the given ID. Computes total students that have
   * attempted, solved, average grade, and names of students that passed.
   *
   * @param eid the ID of the exercise whose statistics are to be updated
   */
  public void updateExerciseStatistics(String eid) {
    final Integer correctAttempts = attemptService.getAllCorrectAttemptsPerExercise(eid);

    final Set<String> uidOfStudentsThatHaveSolved = attemptService.getUidsOfSolvedStudents(eid);

    final int totalStudentsThatHaveAttempted = attemptService.getAllUserThatAttempted(eid).size();
    final int totalStudentsThatHaveSolved = uidOfStudentsThatHaveSolved.size();
    final double averageGradeExercise = attemptService.getAverageGrade(eid);

    final List<String> userNamesThatPassed =
        attemptService.getUserNamesPassed(uidOfStudentsThatHaveSolved);

    final Optional<Exercise> exercise = exerciseService.getExercise(eid);
    if (exercise.isPresent()) {
      final Exercise exerciseObject = exercise.get();
      exerciseObject.updateStats(
          ExerciseStatistic.newStats(
              totalStudentsThatHaveSolved,
              correctAttempts,
              totalStudentsThatHaveAttempted,
              averageGradeExercise,
              userNamesThatPassed,
              uidOfStudentsThatHaveSolved));
      this.exerciseRepository.save(exerciseObject);
    }
  }

  /**
   * Get statistics for a specific topic.
   *
   * @param topicId the topic for which statistics are to be retrieved
   * @return a TopicStatistic object containing the statistics for the specified topic
   */
  public TopicStatistic getTopicStatistics(String topicId) {
    final List<Exercise> exercises = topicService.getAllExercisesNotDraft(topicId);

    if (exercises.isEmpty()) {
      return new TopicStatistic(0.0);
    } else {
      double averageGradesSummed = 0.0;
      for (final Exercise exercise : exercises) {
        final double averageGrade = exercise.getStatistics().averageGrade();
        averageGradesSummed += averageGrade;
      }

      return new TopicStatistic(averageGradesSummed / exercises.size());
    }
  }
}
