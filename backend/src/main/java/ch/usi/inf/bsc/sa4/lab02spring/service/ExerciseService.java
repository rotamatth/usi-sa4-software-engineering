package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.QuestionRepository;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.Optional;
import java.util.Set;

@Service
public class ExerciseService {

    private ExerciseRepository exerciseRepository;
    private QuestionRepository questionRepository;

    @Autowired
    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    /**
     * Returns the exercise with the given id.
     *
     * @param id the id of the exercise to return.
     * @return an optional containing the exercise with the given id if it exists, an empty optional otherwise.
     */
    public Optional<Exercise> getExercise(String id) {
        return exerciseRepository.findById(id);
    }

    /**
     * Creates a new exercise and persists it in the DB.
     *
     * @return the newly created exercise.
     */
    public Exercise createEmptyExercise() {
        Exercise newExercise = new Exercise();
        newExercise = exerciseRepository.save(newExercise);
        return newExercise;
    }

    public Optional<Exercise> addTrueFalseQuestion(String eid, CreateTrueFalseQuestionDTO createTrueFalseQuestionDTO) {
        Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

        if (exerciseOpt.isPresent()) {
            Exercise exercise = exerciseOpt.get();

            String id = createTrueFalseQuestionDTO.id();
            String text = createTrueFalseQuestionDTO.text();
            boolean correctAnswerValue = createTrueFalseQuestionDTO.correctAnswerValue();
            QuestionType questionType = createTrueFalseQuestionDTO.questionType();
            TrueFalseQuestion newQuestion = new TrueFalseQuestion(id, text, correctAnswerValue, questionType);


            exercise.getQuestions().add(newQuestion);
            return Optional.of( this.exerciseRepository.save(exercise));
        }
        else {
            return Optional.empty();
        }

    }

    public Optional<Exercise> addShortAnswerQuestion(String eid, CreateShortAnswerQuestionDTO createShortAnswerQuestionDTO) {
        Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

        if (exerciseOpt.isPresent()) {
            Exercise exercise = exerciseOpt.get();

            String id = createShortAnswerQuestionDTO.id();
            String text = createShortAnswerQuestionDTO.text();
            Set<String> correctAnswerValue = createShortAnswerQuestionDTO.correctAnswerValue();
            QuestionType questionType = createShortAnswerQuestionDTO.questionType();
            ShortQuestion newQuestion = new ShortQuestion(id, text, correctAnswerValue, questionType);


            exercise.getQuestions().add(newQuestion);
            return Optional.of( this.exerciseRepository.save(exercise));
        }
        else {
            return Optional.empty();
        }

    }

    /**
     * Swaps two questions in the exercise with the given id and persists the change in the DB. If the exercise does not exist, indexes are not valid or exercise is not a draft, nothing happens.
     *
     * @param id the id of the exercise to swap questions for.
     * @param first the index of the first question to swap.
     * @param second the index of the second question to swap.
     * @return an optional containing the modified exercise if it exists and the indices are valid, an empty optional otherwise.
     * @spec.modifies the exercise with the given id in the system
     */
    public Optional<Exercise> swapQuestions(String id, Integer first, Integer second) {
        Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

        if (exerciseOpt.isPresent()) {
            Exercise exercise = exerciseOpt.get();
            if (exercise.isValidQuestionIndex(first) && exercise.isValidQuestionIndex(second) && exercise.isDraft()) {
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
     * Closes the draft mode of the exercise with the given id and persists the change in the DB. If the exercise does not exist, nothing happens.
     *
     * @param eid the id of the exercise to close the draft mode for.
     * @return an optional containing the modified exercise if it exists, an empty optional otherwise.
     * @spec.modifies the exercise with the given id in the system
     */
    public Optional<Exercise> closeDraftMode(String eid) {
        Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);

        if (exerciseOpt.isPresent()) {
            Exercise exercise = exerciseOpt.get();
            exercise.closeDraftMode();
            return Optional.of(this.exerciseRepository.save(exercise));
        } else {
            return Optional.empty();
        }
    }

}
