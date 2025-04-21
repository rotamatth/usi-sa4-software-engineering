package ch.usi.inf.bsc.sa4.lab02spring.service;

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

  private final UserRepository userRepository;

  private final ExerciseService exerciseService;
  private final UserService userService;
  private final AttemptService attemptService;

  private static final int PERCERNTAGE = 100;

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
    Optional<User> user = userService.getById(id);
    if (user.isPresent()) {
      User userObject = user.get();
      Statistics oldStats = userObject.getStats();

      // Number of total attempts
      int totalAttempts = attemptService.getByUserId(userObject.getId()).size();

      // Number correct Exercises
      int correctExercises = exerciseService.getCompletedExercise(userObject.getId()).size();

      int incorrectExercises = totalAttempts - correctExercises;
      int totalExercisesAssigned = exerciseService.getAllExercises().size();
      // Total number of exercises assigned to the user (currently assumes all exercises apply)
      double completionRate = 0.0;
      if (totalExercisesAssigned > 0) {
        completionRate = ((double) correctExercises / totalExercisesAssigned * PERCERNTAGE);
      }

      userObject.updateStats(
          oldStats.newStats(
              totalAttempts,
              correctExercises,
              incorrectExercises,
              totalExercisesAssigned,
              completionRate));
      this.userRepository.save(userObject);
      return userObject;
    }
    return null;
  }
}
