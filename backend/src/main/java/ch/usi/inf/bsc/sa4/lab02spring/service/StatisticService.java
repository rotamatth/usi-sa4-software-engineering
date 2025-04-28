package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import java.util.Optional;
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

  /**
   * Constructs a new StatisticService with the required dependencies.
   *
   * @param exerciseService service for managing exercise-related operations
   * @param userService service for managing user-related operations
   * @param attemptService service for managing attempt-related operations
   * @param userRepository repository for managing user data persistence
   */
  @Autowired
  public StatisticService(
      ExerciseService exerciseService,
      UserService userService,
      AttemptService attemptService,
      UserRepository userRepository) {
    this.userRepository = userRepository;
    this.exerciseService = exerciseService;
    this.userService = userService;
    this.attemptService = attemptService;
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

  public ExerciseStatistic updateExerciseStatistics(String id) {
    attemptService.getAttemptsByExerciseId(id);
    return new ExerciseStatistic(0,0);
  }
}
