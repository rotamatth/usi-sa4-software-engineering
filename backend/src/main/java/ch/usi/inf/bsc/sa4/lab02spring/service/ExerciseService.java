package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** Service class responsible for creating, modifying, retrieving and deleting exercises. */
@Service
public class ExerciseService {
  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /** Repository for managing attempt data persistence operations. */
  private final AttemptRepository attemptRepository;

  /** Service for managing user-related operations. */
  private final AttemptService attemptService;

  /**
   * Constructs a new ExerciseService with the specified repositories and user service.
   *
   * @param exerciseRepository the repository for managing exercise data persistence operations
   * @param attemptRepository the repository for managing attempt data persistence operations
   * @param userService the service for managing user-related operations
   */
  @Autowired
  public ExerciseService(
      ExerciseRepository exerciseRepository,
      AttemptRepository attemptRepository,
      UserService userService,
      AttemptService attemptService) {
    this.exerciseRepository = exerciseRepository;
    this.attemptRepository = attemptRepository;
    this.attemptService = attemptService;
  }

  /**
   * Returns the exercise with the given id.
   *
   * @param id the id of the exercise to return.
   * @return an optional containing the exercise with the given id if it exists, an empty optional
   *     otherwise.
   */
  public Optional<Exercise> getExercise(String id) {
    return exerciseRepository.findById(id);
  }

  /**
   * Retrieves all exercises that the user has successfully completed. *
   *
   * @param userid the ID of the user
   * @return a list of exercises that the user has completed
   */
  public List<Exercise> getCompletedExercise(String userid) {
    final List<Exercise> exerciseOpt = this.exerciseRepository.findAll();
    final List<Exercise> exerciseList = new ArrayList<>();
    final List<Attempt> attemptlst = this.attemptRepository.findByUseridContaining(userid);

    if (!exerciseOpt.isEmpty() && !attemptlst.isEmpty()) {
      // Create a map to track which exercise IDs the user has successfully completed
      final Map<String, Boolean> completedExerciseIds = new HashMap<>();

      // Mark exercises as completed based on successful attempts
      for (final Attempt attempt : attemptlst) {
        if (attempt.isSuccessful()) {
          completedExerciseIds.put(attempt.getExerciseid(), true);
        }
      }

      // Add all exercises that have been successfully completed
      for (final Exercise exercise : exerciseOpt) {
        if (completedExerciseIds.containsKey(exercise.getId())) {
          exerciseList.add(exercise);
        }
      }
    }

    return exerciseList;
  }

  /**
   * Creates a new exercise and persists it in the DB.
   *
   * @return the newly created exercise.
   * @spec.modifies the exercise collection in the system by adding a new exercise
   */
  public Exercise createEmptyExercise(String topicid, CreateExerciseDTO createExerciseDTO) {
    Exercise newExercise = new Exercise(createExerciseDTO.title(), createExerciseDTO.description());
    newExercise.setTopicid(topicid);
    newExercise.setDefaultStatistics();
    newExercise = exerciseRepository.save(newExercise);
    return newExercise;
  }

  /**
   * Closes the draft mode of the exercise with the given id and persists the change in the DB. If
   * the exercise does not exist, nothing happens.
   *
   * @param eid the id of the exercise to close the draft mode for.
   * @return an optional containing the modified exercise if it exists, an empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> closeDraftMode(
      String eid, LocalDateTime startTime, LocalDateTime endTime) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      exercise.closeDraftMode();
      if (startTime != null) {
        exercise.setStartTime(startTime);
      }
      if (endTime != null) {
        exercise.setEndTime(endTime);
      }
      return Optional.of(this.exerciseRepository.save(exercise));
    }
    return Optional.empty();
  }

  /**
   * Returns all exercises in the system.
   *
   * @return a collection of all exercises.
   */
  public Collection<Exercise> getAllExercises() {
    return this.exerciseRepository.findAll();
  }

  /**
   * Changes the title of the exercise with the given id and persists the change in the DB. If the
   * exercise does not exist or the exercise is not a draft, nothing happens.
   *
   * @param id the id of the exercise to change the name for.
   * @param title the new title for the exercise.
   * @return an optional containing the modified exercise if it exists, an empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> changeTitle(String id, String title) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      exercise.setTitle(title);
      return Optional.of(this.exerciseRepository.save(exercise));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Changes the description of the exercise with the given id and persists the change in the DB. If
   * the exercise does not exist or the exercise is not a draft, nothing happens.
   *
   * @param id the id of the exercise to change the description for.
   * @param description the new description for the exercise.
   * @return an optional containing the modified exercise if it exists, an empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> changeDescription(String id, String description) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      exercise.setDescription(description);
      return Optional.of(this.exerciseRepository.save(exercise));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Changes the time of the exercise with the given id and persists the change in the DB.
   *
   * @param id the id of the exercise to change the time for
   * @param startTime the new start time (can be null)
   * @param endTime the new end time (can be null)
   * @return an optional containing the modified exercise if it exists, an empty optional otherwise
   */
  public Optional<Exercise> changeTime(String id, LocalDateTime startTime, LocalDateTime endTime) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

    if (exerciseOpt.isPresent()) {
      final Exercise exercise = exerciseOpt.get();
      if (startTime != null) {
        exercise.setStartTime(startTime);
      }
      if (endTime != null) {
        exercise.setEndTime(endTime);
      }
      return Optional.of(this.exerciseRepository.save(exercise));
    }
    return Optional.empty();
  }

  /**
   * Deletes exercise and all its associated attempts from the database.
   *
   * @param id of the exercise to be deleted
   */
  public void deleteExercise(String id) {
    this.exerciseRepository.deleteById(id);
    this.attemptService.deleteAttemptsOfExercise(id);
  }
}
