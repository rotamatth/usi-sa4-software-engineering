package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMultipleChoiceQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseStatsDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SwapQuestionsDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.service.ExerciseService;
import ch.usi.inf.bsc.sa4.lab02spring.service.QuestionService;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The ExerciseController class handles HTTP requests related to exercises. It provides endpoints
 * for retrieving and managing exercises and their questions.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/exercises")
@Tag(
    name = "Exercise Controller",
    description = "Endpoints for retrieving and managing exercises and their questions.")
public class ExerciseController {

  /** The ExerciseService instance for managing exercises. */
  private final ExerciseService exerciseService;

  /** The QuestionService instance for managing questions in exercises. */
  private final QuestionService questionService;

  /** The AttemptService instance for managing attempts. */
  private final AttemptService attemptService;

  /** The StatisticService instance for managing exercise statistics. */
  private final StatisticService statisticService;

  /**
   * Constructor for ExerciseController. Used by Spring Boot to inject dependencies.
   *
   * @param exerciseService the ExerciseService instance
   * @param attemptService the AttemptService instance
   * @param questionService the QuestionService instance
   */
  @Autowired
  public ExerciseController(
      ExerciseService exerciseService,
      AttemptService attemptService,
      QuestionService questionService,
      StatisticService statisticService) {
    this.exerciseService = exerciseService;
    this.attemptService = attemptService;
    this.questionService = questionService;
    this.statisticService = statisticService;
  }

  /**
   * Retrieves all exercises.
   *
   * @return a list of all exercises
   */
  @GetMapping
  @Operation(summary = "Get all exercises", description = "Retrieves a list of all exercises.")
  public List<ExerciseDTO> getAllExercises() {
    final Collection<Exercise> exercises = exerciseService.getAllExercises();
    return exercises.stream().map(ExerciseDTO::new).toList();
  }

  /**
   * Retrieves a specific exercise by its ID.
   *
   * @param id the ID of the exercise
   * @return the exercise if found, otherwise 404
   */
  @GetMapping("/{id}")
  @Operation(summary = "Get exercise by ID", description = "Retrieves an exercise by its ID.")
  public ResponseEntity<ExerciseDTO> getExercise(@PathVariable String id) {
    return ResponseEntity.of(exerciseService.getExercise(id).map(ExerciseDTO::new));
  }

  /**
   * Retrieves all attempts by a user for a specific exercise.
   *
   * @param eid the ID of the exercise
   * @param uid the ID of the user
   * @return list of attempts or 404 if none exist
   */
  @GetMapping("/{eid}/{uid}/attempts")
  @Operation(
      summary = "Get attempts for a user and exercise",
      description = "Retrieves all attempts made by a specific user on a given exercise.")
  public ResponseEntity<List<AttemptDTO>> getAttemptsSpecific(
      @PathVariable String eid, @PathVariable String uid) {
    final List<Attempt> attempts = this.attemptService.getAttemptsByUserIdAndExerciseId(eid, uid);
    if (attempts.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    return ResponseEntity.ok(attempts.stream().map(AttemptDTO::new).toList());
  }

  /**
   * Retrieves statistics for a specific exercise.
   *
   * @param eid the ID of the exercise
   * @return statistics for the exercise or 404 if not found
   */
  @GetMapping("{eid}/statistics")
  @Operation(
      summary = "Get statistics for an exercise",
      description = "Retrieves statistics for a specific exercise.")
  public ResponseEntity<ExerciseStatsDTO> getExerciseStatistics(@PathVariable String eid) {
    final Optional<Exercise> exercise = this.exerciseService.getExercise(eid);
    return exercise
        .map(
            value ->
                ResponseEntity.ok(
                    new ExerciseStatsDTO(
                        value.getStatistics(), statisticService.getQuestionStatistics(eid))))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  /**
   * Retrieves all completed exercises by a specific user.
   *
   * @param userid the ID of the user
   * @return list of completed exercises
   */
  @GetMapping("/completed/{userid}")
  @Operation(
      summary = "Get completed exercises by user",
      description = "Retrieves all exercises completed by the specified user.")
  public List<ExerciseDTO> getCompletedExercise(@PathVariable String userid) {

    final List<Exercise> exercise = this.exerciseService.getCompletedExercise(userid);
    return exercise.stream().map(ExerciseDTO::new).collect(Collectors.toList());
  }

  /**
   * Adds a new true/false question to an exercise.
   *
   * @param id the ID of the exercise
   * @param createTrueFalseQuestionDTO the new question details
   * @return updated exercise with the new question
   */
  @PostMapping("/{id}/addTrueFalseQuestion")
  @Operation(
      summary = "Add a true/false question",
      description =
          "Adds a new true/false question to the specified exercise."
              + " questionIndexForVariant should be null if you want to add a new question "
              + "or an index of an existing question "
              + "if you want to add a variant to the existing question.")
  public ResponseEntity<ExerciseDTO> createTrueFalseQuestion(
      @PathVariable String id, @RequestBody CreateTrueFalseQuestionDTO createTrueFalseQuestionDTO) {
    return ResponseEntity.of(
        questionService.addTrueFalseQuestion(id, createTrueFalseQuestionDTO).map(ExerciseDTO::new));
  }

  /**
   * Adds a new short answer question to an exercise.
   *
   * @param id the ID of the exercise
   * @param createShortAnswerQuestionDTO the new question details
   * @return updated exercise with the new question
   */
  @PostMapping("/{id}/addShortAnswerQuestion")
  @Operation(
      summary = "Add a short answer question",
      description =
          "Adds a new short answer question to the specified exercise. "
              + "questionIndexForVariant should be null if you want to add a new question "
              + "or an index of an existing question if you want to add a variant to the existing question.")
  public ResponseEntity<ExerciseDTO> createShortAnswerQuestion(
      @PathVariable String id,
      @RequestBody CreateShortAnswerQuestionDTO createShortAnswerQuestionDTO) {
    return ResponseEntity.of(
        questionService
            .addShortAnswerQuestion(id, createShortAnswerQuestionDTO)
            .map(ExerciseDTO::new));
  }

  /**
   * Retrieves all attempts of an exercise and displays statistics.
   *
   * @param id the ID of the exercise
   * @return list of attempts for that exercise
   */
  @GetMapping("/{id}/stats")
  @Operation(
      summary = "Get statistics for an exercise",
      description = "Returns all attempts for the exercise, useful for teachers.")
  public ResponseEntity<List<AttemptDTO>> getExerciseStats(@PathVariable String id) {
    final Optional<Exercise> exercise = this.exerciseService.getExercise(id);
    if (exercise.isPresent()) {
      return ResponseEntity.ok(
          attemptService.getAttemptsByExerciseId(id).stream().map(AttemptDTO::new).toList());
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Retrieves all attempts of an exercise by a specific user.
   *
   * @param id the ID of the exercise
   * @param uid the ID of the user
   * @return list of attempts for that exercise and user
   */
  @GetMapping("/{id}/stats/{uid}")
  @Operation(
      summary = "Get attempts for an exercise by user",
      description = "Returns all attempts for the exercise for a specific user.")
  public ResponseEntity<List<AttemptDTO>> getExerciseStatsByUser(
      @PathVariable String id, @PathVariable String uid) {
    final Optional<Exercise> exercise = this.exerciseService.getExercise(id);
    if (exercise.isPresent()) {
      return ResponseEntity.ok(
          attemptService.getAttemptsByUserIdAndExerciseId(id, uid).stream()
              .map(AttemptDTO::new)
              .toList());
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Adds a new multiple choice question to an exercise.
   *
   * @param id the ID of the exercise
   * @param createMultipleChoiceQuestionDTO the new question details
   * @return updated exercise with the new question
   */
  @PostMapping("/{id}/addMultipleChoiceQuestion")
  @Operation(
      summary = "Add a multiple choice question",
      description =
          "Adds a new multiple choice question to the specified exercise. "
              + "questionIndexForVariant should be null if you want to add a new question "
              + "or an index of an existing question if you want to add a variant to the existing question.")
  public ResponseEntity<ExerciseDTO> createMultipleChoiceQuestion(
      @PathVariable String id,
      @RequestBody CreateMultipleChoiceQuestionDTO createMultipleChoiceQuestionDTO) {
    return ResponseEntity.of(
        questionService
            .addMultipleChoiceQuestion(id, createMultipleChoiceQuestionDTO)
            .map(ExerciseDTO::new));
  }

  /**
   * Deletes a question from an exercise by index.
   *
   * @param id the ID of the exercise
   * @param questionIndex the index of the question to delete
   * @param variantIndex the index of the variant to delete (optional)
   * @return updated exercise without the deleted question
   */
  @DeleteMapping("/{id}/deleteQuestion/{questionIndex}")
  @Operation(
      summary = "Delete question from exercise",
      description =
          "Deletes a question at the given index from the specified exercise. "
              + "If the variantIndex is provided,"
              + " it will delete the variant at that index instead of the whole question.")
  public ResponseEntity<ExerciseDTO> deleteQuestion(
      @PathVariable String id,
      @PathVariable int questionIndex,
      @RequestParam(required = false) Integer variantIndex) {
    return ResponseEntity.of(
        questionService.deleteQuestion(id, questionIndex, variantIndex).map(ExerciseDTO::new));
  }

  /**
   * Disables draft mode of an exercise, finalizing it.
   *
   * @param id the ID of the exercise
   * @return the updated exercise with draft mode disabled
   */
  @PostMapping("/{id}/closeDraftMode")
  @Operation(
      summary = "Close draft mode",
      description = "Disables draft mode of the exercise and optionally sets start and end dates.")
  public ResponseEntity<ExerciseDTO> closeDraftMode(
      @PathVariable String id,
      @RequestParam(required = false) LocalDateTime startTime,
      @RequestParam(required = false) LocalDateTime endTime) {
    return ResponseEntity.of(
        exerciseService.closeDraftMode(id, startTime, endTime).map(ExerciseDTO::new));
  }

  /**
   * Swaps two questions within an exercise.
   *
   * @param id the ID of the exercise
   * @param swapQuestionsDTO DTO containing indices of questions to be swapped
   * @return updated exercise with questions swapped
   */
  @PostMapping("/{id}/swapQuestions")
  @Operation(
      summary = "Swap two questions",
      description = "Swaps the positions of two questions in the specified exercise.")
  public ResponseEntity<ExerciseDTO> swapQuestions(
      @PathVariable String id, @RequestBody SwapQuestionsDTO swapQuestionsDTO) {
    return ResponseEntity.of(
        questionService
            .swapQuestions(id, swapQuestionsDTO.first(), swapQuestionsDTO.second())
            .map(ExerciseDTO::new));
  }

  /**
   * Changes the title of an exercise.
   *
   * @param id the ID of the exercise
   * @param title the new title
   * @return updated exercise with the new title
   */
  @PostMapping("/{id}/changeTitle")
  @Operation(
      summary = "Change exercise title",
      description = "Changes the title of the specified exercise.")
  public ResponseEntity<ExerciseDTO> changeName(
      @PathVariable String id, @RequestParam String title) {
    return ResponseEntity.of(exerciseService.changeTitle(id, title).map(ExerciseDTO::new));
  }

  /**
   * Changes the description of an exercise.
   *
   * @param id the ID of the exercise
   * @param description the new description
   * @return updated exercise with the new description
   */
  @PostMapping("/{id}/changeDescription")
  @Operation(
      summary = "Change exercise description",
      description = "Changes the description of the specified exercise.")
  public ResponseEntity<ExerciseDTO> changeDescription(
      @PathVariable String id, @RequestParam String description) {
    return ResponseEntity.of(
        exerciseService.changeDescription(id, description).map(ExerciseDTO::new));
  }

  /**
   * Sets the common text of a variable question in an exercise.
   *
   * @param id the ID of the exercise
   * @param questionIndex the index of the question
   * @param commonText the new common text
   * @return updated exercise with the new common text
   */
  @PostMapping("/{id}/{questionIndex}/setCommonText")
  @Operation(
      summary = "Set common text for variable question",
      description = "Sets the common text for a variable question in the specified exercise.")
  public ResponseEntity<ExerciseDTO> setCommonText(
      @PathVariable String id, @PathVariable int questionIndex, @RequestParam String commonText) {
    return ResponseEntity.of(
        questionService.setCommonText(id, questionIndex, commonText).map(ExerciseDTO::new));
  }

  /**
   * Changes the time of an exercise.
   *
   * @param id the ID of the exercise
   * @param startTime the new start time (optional)
   * @param endTime the new end time (optional)
   * @return updated exercise with the new time settings
   */
  @PostMapping("/{id}/changeTime")
  @Operation(
      summary = "Change exercise time",
      description = "Changes the start and/or end time of the specified exercise.")
  public ResponseEntity<ExerciseDTO> changeTime(
      @PathVariable String id,
      @RequestParam(required = false) LocalDateTime startTime,
      @RequestParam(required = false) LocalDateTime endTime) {
    return ResponseEntity.of(
        exerciseService.changeTime(id, startTime, endTime).map(ExerciseDTO::new));
  }
}
