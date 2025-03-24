package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;

import java.util.ArrayList;
import java.util.List;

public class Exercise extends Item {

    private List<Question> questions;

    public Exercise() {
        super("New exercise", "", "");
        this.questions = new ArrayList<>();
    }

    public List<Question> getQuestions() {
        return questions;
    }
}
