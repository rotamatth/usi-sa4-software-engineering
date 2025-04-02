package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.service.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/exercises")
@Tag(name="Exercise Controller", description = "Everything that has to do with getting, creating and changing exercises")
public class ExerciseController {

    private ExerciseService exerciseService;

    @Autowired
    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Gets exercise by id",
            description = "Gets exercise by id."
    )
    public ResponseEntity<Exercise> getExercise(@PathVariable String id) {
        return ResponseEntity.of(exerciseService.getExercise(id));
    }

    /**
     * Adds a new TF Question.
     */
    @PostMapping("/{id}/addTrueFalseQuestion")
    public ResponseEntity<Exercise> createTrueFalseQuestion(@PathVariable String id, @RequestBody CreateTrueFalseQuestionDTO createTrueFalseQuestionDTO) {
        return ResponseEntity.of(exerciseService.addTrueFalseQuestion(id, createTrueFalseQuestionDTO));
    }

    /**
     * Adds a new TF Question.
     */
    @PostMapping("/{id}/addShortAnswerQuestion")
    public ResponseEntity<Exercise> createShortAnswerQuestion(@PathVariable String id, @RequestBody CreateShortAnswerQuestionDTO createShortAnswerQuestionDTO) {
        return ResponseEntity.of(exerciseService.addShortAnswerQuestion(id, createShortAnswerQuestionDTO));
    }

    /**
     * Disables the draft mode of an exercise so it cannot be changed anymore.
     *
     * @param id the id of the exercise
     * @return the exercise with the draft mode disabled
     */
    @PostMapping("/{id}/closeDraftMode")
    public ResponseEntity<Exercise> closeDraftMode(@PathVariable String id) {
        return ResponseEntity.of(exerciseService.closeDraftMode(id));
    }

    /**
     * Swaps two questions in the exercise.
     *
     * @param id the id of the exercise
     * @param first the index of the first question
     * @param second the index of the second question
     * @return the exercise with the questions swapped, if it exists and the indices are valid
     */
    @PostMapping("/{id}/swapQuestions")
    public ResponseEntity<Exercise> swapQuestions(@PathVariable String id, @RequestBody Integer first, @RequestBody Integer second) {
        return ResponseEntity.of(exerciseService.swapQuestions(id, first, second));
    }

}
