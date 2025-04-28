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
  /** Repository for managing attempt data persistence operations. */
  private final AttemptRepository attemptRepository;

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /** Service for managing user-related operations. */
  private final UserService userService;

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

  public Integer getAllCorrectAttemptsPerExercise(String eid){
     List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
        int correctAttempts = 0;
        for (Attempt attempt : attempts) {
            if (attempt.isSuccessful()) {
                correctAttempts++;
            }
        }
        return correctAttempts;
  }


  /**
   * Checks if a user has already attempted an exercise successfully.
   *
   * @param eid the ID of the exercise
   * @param uid the ID of the user
   * @return true if the user has not attempted the exercise successfully, false otherwise
   */

  public boolean checkExistingUserAttempt(String eid, String uid) {
    List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);

    for (Attempt attempt : attempts) {
      if(attempt.isSuccessful() && attempt.getUserid().equals(uid)){
        return false;
      }
    }
    return true;
  }


  public int getNumberOfStudent(String exerciseId) {
    List<Attempt> attempts = attemptRepository.findByExerciseidContaining(exerciseId);
    int numberOfStudents = 0;
    for (Attempt attempt : attempts) {
      if(!checkExistingUserAttempt(exerciseId, attempt.getUserid())) {
        numberOfStudents++;
      }
    }

  return numberOfStudents;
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
