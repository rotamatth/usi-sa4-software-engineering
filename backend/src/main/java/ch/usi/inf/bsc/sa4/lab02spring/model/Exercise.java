package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "exercises")
public class Exercise extends Item {

    private List<Question> questions;

    @PersistenceConstructor
    public Exercise(String id, String title, String description, String icon, List<Question> questions) {
        super(id, title, description, icon);
        this.questions = questions;
    }

    /**
     * Constructor for a new exercise with some initial data
     * @param title title of the exercise
     * @param description description of the exercise
     * @param icon icon of the exercise
     * @param questions list of questions of the exercise
     */
    public Exercise(String title, String description, String icon, List<Question> questions) {
        super(title, description, icon);
        this.questions = questions;
    }

    /**
     * Constructor for a new empty exercise
     */
    public Exercise() {
        super("New exercise", "", "");
        this.questions = new ArrayList<>();
    }

    public List<Question> getQuestions() {
        return questions;
    }
}
