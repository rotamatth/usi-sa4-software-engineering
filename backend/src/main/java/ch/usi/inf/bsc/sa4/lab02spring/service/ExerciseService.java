package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMultipleChoiceQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.MultipleChoiceQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.ShortQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for managing exercises, including creating, modifying, and retrieving
 * exercises and their associated questions.
 */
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
      UserService userService) {
    this.exerciseRepository = exerciseRepository;
    this.attemptRepository = attemptRepository;
    this.attemptService = new AttemptService(attemptRepository, exerciseRepository, userService);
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
   * Retrieves a specific exercise and feedback for the given user. Feedback is taken from the
   * user's attempt on the specified exercise.
   *
   * @param id the ID of the exercise
   * @param userid the ID of the user
   * @return a map containing the exercise (as Optional) and feedback text
   */
  public Map<String, Object> getSpecificExerciseWithFeedback(String id, String userid) {
    final Map<String, Object> result = new HashMap<>();
    String feedback = "";

    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);
    final List<Attempt> attemptlst = this.attemptRepository.findByUseridContaining(userid);

    if (exerciseOpt.isPresent() && !attemptlst.isEmpty()) {
      for (final Attempt attempt : attemptlst) {
        if (attempt.getExerciseid().equals(id)) {
          result.put("exercise", exerciseOpt);
          result.put("feedback", attempt.getFeedback());
        }
      }
    } else {

      result.put("exercise", Optional.empty());
      feedback = "Exercise not found or not completed successfully";
      result.put("feedback", feedback);
    }
    return result;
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
    newExercise = exerciseRepository.save(newExercise);
    return newExercise;
  }

  /**
   * Adds a true/false question to the exercise with the given ID and persists the change in the DB.
   * The question will only be added if the exercise exists and is in draft mode.
   *
   * @param eid the ID of the exercise to which the question should be added
   * @param createTrueFalseQuestionDTO the DTO containing the question text and correct answer
   * @return an Optional containing the modified exercise if the question is successfully added, or
   *     an empty Optional otherwise
   * @spec.modifies the exercise with the given ID in the system
   */
  public Optional<Exercise> addTrueFalseQuestion(
      String eid, CreateTrueFalseQuestionDTO createTrueFalseQuestionDTO) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();

      final String text = createTrueFalseQuestionDTO.text();
      final boolean correctAnswerValue = createTrueFalseQuestionDTO.correctAnswerValue();
      final TrueFalseQuestion newQuestion = new TrueFalseQuestion(text, correctAnswerValue);

      exercise.addQuestion(newQuestion);
      return Optional.of(this.exerciseRepository.save(exercise));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Adds a short answer question to the exercise with the given id and persists the change in the
   * DB. If the exercise does not exist, exercise is not a draft, nothing happens.
   *
   * @param eid the id of the exercise to add the question to.
   * @param createShortAnswerQuestionDTO the DTO containing the data for the new question.
   * @return an optional containing the modified exercise if the question has been added, an empty
   *     optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> addShortAnswerQuestion(
      String eid, CreateShortAnswerQuestionDTO createShortAnswerQuestionDTO) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();

      final String text = createShortAnswerQuestionDTO.text();
      final Set<String> correctAnswerValue = createShortAnswerQuestionDTO.requiredKeywords();
      final ShortQuestion newQuestion = new ShortQuestion(text, correctAnswerValue);

      exercise.addQuestion(newQuestion);
      return Optional.of(this.exerciseRepository.save(exercise));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Adds a multiple choice question to the exercise with the given id and persists the change in
   * the DB. If the exercise does not exist, exercise is not a draft or submitted data is
   * inconsistent (correctOptions are not valid indices for options), nothing happens.
   *
   * @param eid the id of the exercise to add the question to.
   * @param createMultipleChoiceQuestionDTO the DTO containing the data for the new question.
   * @return an optional containing the modified exercise if the question has been added, an empty
   *     optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> addMultipleChoiceQuestion(
      String eid, CreateMultipleChoiceQuestionDTO createMultipleChoiceQuestionDTO) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();

      final String text = createMultipleChoiceQuestionDTO.text();
      final List<String> options = createMultipleChoiceQuestionDTO.options();
      final Set<Integer> correctOptions = createMultipleChoiceQuestionDTO.correctOptions();

      for (final Integer i : correctOptions) {
        if (i < 0 || i >= options.size()) {
          return Optional.empty();
        }
      }

      final MultipleChoiceQuestion newQuestion =
          new MultipleChoiceQuestion(text, options, correctOptions);

      exercise.addQuestion(newQuestion);
      return Optional.of(this.exerciseRepository.save(exercise));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Swaps two questions in the exercise with the given id and persists the change in the DB. If the
   * exercise does not exist, indexes are not valid or exercise is not a draft, nothing happens.
   *
   * @param id the id of the exercise to swap questions for.
   * @param first the index of the first question to swap.
   * @param second the index of the second question to swap.
   * @return an optional containing the modified exercise if it exists and the indices are valid, an
   *     empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> swapQuestions(String id, Integer first, Integer second) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidQuestionIndex(first) && exercise.isValidQuestionIndex(second)) {
        exercise.swapQuestions(first, second);
        return Optional.of(this.exerciseRepository.save(exercise));
      } else {
        return Optional.empty();
      }
    } else {
      return Optional.empty();
    }
  }

  /**
   * Closes the draft mode of the exercise with the given id and persists the change in the DB. If
   * the exercise does not exist, nothing happens.
   *
   * @param eid the id of the exercise to close the draft mode for.
   * @return an optional containing the modified exercise if it exists, an empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> closeDraftMode(String eid) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      exercise.closeDraftMode();
      return Optional.of(this.exerciseRepository.save(exercise));
    } else {
      return Optional.empty();
    }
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
   * Deletes a question at questionIndex from the exercise with the given id and persists the change
   * in the DB. If the exercise does not exist, questionIndex is not valid or exercise is not a
   * draft, nothing happens.
   *
   * @param id the id of the exercise to delete the question from.
   * @param questionIndex the index of the question to delete.
   * @return an optional containing the exercise with the question removed if it exists, an empty
   *     optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> deleteQuestion(String id, int questionIndex) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidQuestionIndex(questionIndex)) {
        exercise.deleteQuestion(questionIndex);
        return Optional.of(this.exerciseRepository.save(exercise));
      } else {
        return Optional.empty();
      }
    } else {
      return Optional.empty();
    }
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
   * Deletes exercise and all its associated attempts from the database.
   *
   * @param id of the exercise to be deleted
   */
  public void deleteExercise(String id) {
    this.exerciseRepository.deleteById(id);
    this.attemptService.deleteAttemptsOfExercise(id);
  }
}
