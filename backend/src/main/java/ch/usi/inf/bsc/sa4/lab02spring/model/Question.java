package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

@Document(collection = "questions") // All question types in one collection
public abstract class Question<T> {

    @Id
    private String id;
    private String text; // The question prompt
    private T correctAnswerValue; // The correct answer
    private final QuestionType QuestionType;

    public Question(String id, String text, T correctAnswerValue, QuestionType QuestionType) {
        this.id = id;
        this.text = text;
        this.correctAnswerValue = correctAnswerValue;
        this.QuestionType = QuestionType;
    }

    public String getId() {return id;}
    public String getText() {return text;}
    public T getCorrectAnswerValue() {return correctAnswerValue;}
    public QuestionType getQuestionType() {return QuestionType;}

    /**
     * Returns whether the provided answer is correct for this question
     *
     * @param studentAnswer the answer provided by the student
     * @return true if the answer is correct, false otherwise
     */
    public abstract boolean checkAnswer(Answer<T> studentAnswer);
}
