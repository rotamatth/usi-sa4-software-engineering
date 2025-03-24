package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Question;

import java.util.List;

public class ExerciseDTO extends ItemDTO {
    private String id;
    private final List<Question> questions;

    public ExerciseDTO(Exercise exercise) {
        super(exercise);
        this.id = exercise.getId();
        this.questions = exercise.getQuestions();
    }

    public List<Question> getQuestions() {
        return questions;
    }
}
