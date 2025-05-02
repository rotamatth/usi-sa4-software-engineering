package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.*;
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
  public Integer getAllCorrectAttemptsPerExercise(String eid) {
    List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
    int correctAttempts = 0;
    for (Attempt attempt : attempts) {
      if (attempt.isSuccessful()) {
        correctAttempts++;
      }
    }
    return correctAttempts;
  }

  public Set<String> getUidsOfSolvedStudents(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
    final Set<String> uids = new HashSet<>();
    for (Attempt attempt : attempts) {
      if (attempt.isSuccessful()) {
        uids.add(attempt.getUserid());
      }
    }
    return uids;
  }

  public Set<String> getAllUserThatAttempted(String eid) {
    final List<Attempt> allAttempts = attemptRepository.findByExerciseidContaining(eid);
    final Set<String> uids = new HashSet<>();

    for (final Attempt attempt : allAttempts) {
      uids.add(attempt.getUserid());
    }

    return uids;
  }

  public double getAverageGrade(String eid) {
    final List<Attempt> attempts = attemptRepository.findByExerciseidContaining(eid);
    double totalGrade = 0.0;
    for (Attempt attempt : attempts) {
      List<Boolean> answers = attempt.getCheckedAnswers();
      final long falseCount = answers.stream().filter(e -> e.equals(false)).count();
      final long trueCount = answers.size() - falseCount;

      totalGrade += (double) trueCount / answers.size() * 100;
    }

    return totalGrade / attempts.size();
  }

  public List<String> getUserNamesPassed(Set<String> uid) {
    List<User> users = userService.getAllUsers();

    List<String> names = new ArrayList<>();

    for (User user : users) {
      if (uid.contains(user.getId())) {
        names.add(user.getName());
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

  public Optional<Attempt> getAttemptById(String a1) {
    return attemptRepository.findById(a1);
  }

  public List<Attempt> getAttemptsByUserId(String u1) {
    return attemptRepository.findByUseridContaining(u1);
  }

  public boolean deleteAttempt(String a1) {
    final Optional<Attempt> attempt = attemptRepository.findById(a1);
    if (attempt.isPresent()) {
      attemptRepository.delete(attempt.get());
      return true;
    }
    return false;
  }
}
