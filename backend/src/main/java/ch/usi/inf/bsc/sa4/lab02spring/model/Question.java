package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "questions") // All question types in one collection
public abstract class Question<T> {

    @Id
    private String id;
    private String text; // The question prompt
    private T correctAnswerValue; // The correct answer

    public Question(String id, String text, T correctAnswerValue) {
        this.id = id;
        this.text = text;
        this.correctAnswerValue = correctAnswerValue;
    }

    public String getId() {return id;}
    public String getText() {return text;}
    public T getCorrectAnswerValue() {return correctAnswerValue;}

    /**
     * Returns whether the provided answer is correct for this question
     *
     * @param studentAnswer the answer provided by the student
     * @return true if the answer is correct, false otherwise
     */
    public abstract boolean checkAnswer(Answer<T> studentAnswer);
}
