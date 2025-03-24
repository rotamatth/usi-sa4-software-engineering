package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "exercises")
public class Exercise extends Item {

    @Id
    private String id;
    private List<Question> questions;

    public Exercise() {
        super("New exercise", "", "");
        this.questions = new ArrayList<>();
    }

    @PersistenceConstructor
    public Exercise(String id, String title, String description, String icon, List<Question> questions) {
        super(title, description, icon);
        this.id = id;
        this.questions = questions;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public String getId() {
        return id;
    }
}
