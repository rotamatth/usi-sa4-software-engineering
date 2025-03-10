package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "questions") // All question types in one collection
public abstract class Question {

    @Id
    private String id;
    private String text; // The question prompt

    @PersistenceConstructor
    public Question(String id, String text) {
        this.id = id;
        this.text = text;
    }

    public Question(String text) {
        this.text = text;
    }

    public String getId() {return id;}
    public void setId(String id) {this.id = id;}
    public String getText() {return text;}
    public void setText(String text) {this.text = text;}

    /**
     * Abstract method to check if a student's answer is correct.
     * Subclasses implement this according to their rules.
     */
    public abstract boolean checkAnswer(Object studentAnswer);
}
