package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** A service class to support attempt management. */
@Service
public class AttemptService {
  private final AttemptRepository attemptRepository;
  private final ExerciseRepository exerciseRepository;
  private final UserService userService;

  @Autowired
  public AttemptService(
      AttemptRepository attemptRepository,
      ExerciseRepository exerciseRepository,
      UserService userService) {
    this.attemptRepository = attemptRepository;
    this.exerciseRepository = exerciseRepository;
    this.userService = userService;
  }

  /**
   * If createAttemptDTO data is valid, creates a new attempt and persists it in the DB.
   *
   * @param createAttemptDTO the data to create a new attempt.
   * @return optional with the newly created attempt if data was valid, empty optional otherwise.
   * @spec.requires <code>createAttemptDTO != null</code>
   */
  public Optional<Attempt> createAttempt(CreateAttemptDTO createAttemptDTO) {
    Optional<Exercise> exerciseOpt = exerciseRepository.findById(createAttemptDTO.exerciseid());
    Optional<User> userOpt = userService.getById(createAttemptDTO.userid());

    if (exerciseOpt.isPresent() && userOpt.isPresent() && !exerciseOpt.get().isDraft()) {
      Exercise exercise = exerciseOpt.get();
      try {
        // creating the attempt might fail if the creation data is invalid for any answer within the
        // attempt
        Attempt newAttempt =
            new Attempt(
                createAttemptDTO.userid(),
                createAttemptDTO.exerciseid(),
                createAttemptDTO.answers());
        if (exercise.isValidAttempt(newAttempt)) {
          boolean status = exercise.checkAttempt(newAttempt);
          newAttempt.setSuccessful(status);
          return Optional.of(this.attemptRepository.save(newAttempt));
        } else {
          return Optional.empty();
        }
      } catch (Exception e) {
        return Optional.empty();
      }
    } else {
      return Optional.empty();
    }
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
    List<Attempt> attempts = attemptRepository.findByExerciseidContaining(exerciseId);
    for (Attempt attempt : attempts) {
      attemptRepository.delete(attempt);
    }
  }
}
