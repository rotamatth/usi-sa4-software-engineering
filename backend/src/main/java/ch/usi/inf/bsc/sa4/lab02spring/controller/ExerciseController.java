package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMultipleChoiceQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SwapQuestionsDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.service.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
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

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/exercises")
@Tag(
    name = "Exercise Controller",
    description = "Everything that has to do with getting, creating and changing exercises")
public class ExerciseController {

  private ExerciseService exerciseService;
  private AttemptService attemptService;

  @Autowired
  public ExerciseController(ExerciseService exerciseService, AttemptService attemptService) {
    this.exerciseService = exerciseService;
    this.attemptService = attemptService;
  }

  @GetMapping
  public List<ExerciseDTO> getAllExercises() {
    var exercises = exerciseService.getAllExercises();
    return exercises.stream().map(ExerciseDTO::new).toList();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Gets exercise by id", description = "Gets exercise by id.")
  public ResponseEntity<ExerciseDTO> getExercise(@PathVariable String id) {
    return ResponseEntity.of(exerciseService.getExercise(id).map(ExerciseDTO::new));
  }

  @GetMapping("/{id}/{userid}")
  public ResponseEntity<Map<String, Object>> getExercise(
      @PathVariable String id, @RequestParam String userid) {
    Map<String, Object> result = exerciseService.getSpecificExerciseWithFeedback(id, userid);
    Optional<Exercise> exerciseOpt = (Optional<Exercise>) result.get("exercise");

    if (exerciseOpt.isPresent()) {
      return ResponseEntity.ok(result);
    } else {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }
  }

  @Operation(
      summary = "Gets attempts by uid and eid",
      description =
          "Gets all the attempts of one user on a specific exercise. Returns a list of attempts "
              + "if any, otherwise 404.")
  @GetMapping("/{eid}/{uid}/attempts")
  public ResponseEntity<List<AttemptDTO>> getAttemptsSpecific(
      @PathVariable String eid, @PathVariable String uid) {
    var attempts = this.attemptService.getAttemptsByUserIdAndExerciseId(eid, uid);
    if (attempts.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    return ResponseEntity.ok(attempts.stream().map(AttemptDTO::new).toList());
  }

  /**
   * all completed exercises by specific user
   *
   * @param userid the id of the specific user
   * @return all completed exercise with the specific user.
   */
  @GetMapping("/completed/{userid}")
  public List<ExerciseDTO> getCompletedExercise(@PathVariable String userid) {

    var exercise = this.exerciseService.getCompletedExercise(userid);
    return exercise.stream().map(ExerciseDTO::new).collect(Collectors.toList());
  }

  /**
   * Adds a new true/false question.
   *
   * @param id the id of the exercise
   * @param createTrueFalseQuestionDTO the DTO containing the data for the new question
   * @return the exercise with the question added, if it exists
   */
  @PostMapping("/{id}/addTrueFalseQuestion")
  public ResponseEntity<ExerciseDTO> createTrueFalseQuestion(
      @PathVariable String id, @RequestBody CreateTrueFalseQuestionDTO createTrueFalseQuestionDTO) {
    return ResponseEntity.of(
        exerciseService.addTrueFalseQuestion(id, createTrueFalseQuestionDTO).map(ExerciseDTO::new));
  }

  /**
   * Adds a new short answer question.
   *
   * @param id the id of the exercise
   * @param createShortAnswerQuestionDTO the DTO containing the data for the new question
   * @return the exercise with the question added, if it exists
   */
  @PostMapping("/{id}/addShortAnswerQuestion")
  public ResponseEntity<ExerciseDTO> createShortAnswerQuestion(
      @PathVariable String id,
      @RequestBody CreateShortAnswerQuestionDTO createShortAnswerQuestionDTO) {
    return ResponseEntity.of(
        exerciseService
            .addShortAnswerQuestion(id, createShortAnswerQuestionDTO)
            .map(ExerciseDTO::new));
  }

  @GetMapping("/{id}/stats")
  @Operation(
      summary = "Gets exercise by id and shows stats",
      description = "Gets exercise by id and shows stats for teacher POV. Trigger change")
  public ResponseEntity<List<AttemptDTO>> getExerciseStats(@PathVariable String id) {
    var exercise = this.exerciseService.getExercise(id);
    if (exercise.isPresent()) {
      return ResponseEntity.ok(
          attemptService.getAttemptsByExerciseId(id).stream().map(AttemptDTO::new).toList());
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Adds a new multiple choice question.
   *
   * @param id the id of the exercise
   * @param createMultipleChoiceQuestionDTO the DTO containing the data for the new question
   * @return the exercise with the question added, if it exists and the correctOptions are valid
   *     indices for the options
   */
  @PostMapping("/{id}/addMultipleChoiceQuestion")
  public ResponseEntity<ExerciseDTO> createMultipleChoiceQuestion(
      @PathVariable String id,
      @RequestBody CreateMultipleChoiceQuestionDTO createMultipleChoiceQuestionDTO) {
    return ResponseEntity.of(
        exerciseService
            .addMultipleChoiceQuestion(id, createMultipleChoiceQuestionDTO)
            .map(ExerciseDTO::new));
  }

  /**
   * Deletes a question from exercise.
   *
   * @param id the id of the exercise
   * @param questionIndex the index of the question to delete
   * @return the exercise with the question deleted, if it exists and the index is valid
   */
  @DeleteMapping("/{id}/deleteQuestion/{questionIndex}")
  public ResponseEntity<ExerciseDTO> deleteQuestion(
      @PathVariable String id, @PathVariable int questionIndex) {
    return ResponseEntity.of(
        exerciseService.deleteQuestion(id, questionIndex).map(ExerciseDTO::new));
  }

  /**
   * Disables the draft mode of an exercise so it cannot be changed anymore.
   *
   * @param id the id of the exercise
   * @return the exercise with the draft mode disabled
   */
  @PostMapping("/{id}/closeDraftMode")
  public ResponseEntity<ExerciseDTO> closeDraftMode(@PathVariable String id) {
    return ResponseEntity.of(exerciseService.closeDraftMode(id).map(ExerciseDTO::new));
  }

  /**
   * Swaps two questions in the exercise.
   *
   * @param id the id of the exercise
   * @param swapQuestionsDTO the DTO containing the indices of the questions to swap
   * @return the exercise with the questions swapped, if it exists and the indices are valid
   */
  @PostMapping("/{id}/swapQuestions")
  public ResponseEntity<ExerciseDTO> swapQuestions(
      @PathVariable String id, @RequestBody SwapQuestionsDTO swapQuestionsDTO) {
    return ResponseEntity.of(
        exerciseService
            .swapQuestions(id, swapQuestionsDTO.first(), swapQuestionsDTO.second())
            .map(ExerciseDTO::new));
  }

  /**
   * Change the title of the exercise.
   *
   * @param id the id of the exercise
   * @param title the new title for the exercise
   * @return the exercise with the title changed, if it exists
   */
  @PostMapping("/{id}/changeTitle")
  public ResponseEntity<ExerciseDTO> changeName(
      @PathVariable String id, @RequestParam String title) {
    return ResponseEntity.of(exerciseService.changeTitle(id, title).map(ExerciseDTO::new));
  }

  /**
   * Change the description of the exercise.
   *
   * @param id the id of the exercise
   * @param description the new description for the exercise
   * @return the exercise with the description changed, if it exists
   */
  @PostMapping("/{id}/changeDescription")
  public ResponseEntity<ExerciseDTO> changeDescription(
      @PathVariable String id, @RequestParam String description) {
    return ResponseEntity.of(
        exerciseService.changeDescription(id, description).map(ExerciseDTO::new));
  }
}
