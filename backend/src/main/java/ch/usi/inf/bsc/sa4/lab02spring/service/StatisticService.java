package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatisticService {

  private final UserRepository userRepository;

  private final ExerciseService exerciseService;
  private final UserService userService;
  private final AttemptService attemptService;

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

  public User updateStatistics(String id) {
    Optional<User> user = userService.getById(id);
    if (user.isPresent()) {
      User userObject = user.get();
      Statistics old_stats = userObject.getStats();

      // Number of total attempts
      int totalAttempts = attemptService.getByUserId(userObject.getId()).size();

      // Number correct Exercises
      int correctExercises = exerciseService.getCompletedExercise(userObject.getId()).size();

      int incorrectExercises = totalAttempts - correctExercises;
      int totalExercisesAssigned =
          exerciseService
              .getAllExercises()
              .size(); // TODO: this is a temporary solution, we need to get the exercises assigned
      // to the user

      double completionRate =
          totalExercisesAssigned > 0
              ? (double) (correctExercises / totalExercisesAssigned * 100)
              : 0.0f;

      userObject.updateStats(
          old_stats.newStats(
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
