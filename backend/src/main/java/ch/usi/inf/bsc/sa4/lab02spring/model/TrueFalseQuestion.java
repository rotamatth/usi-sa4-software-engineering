package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "questions")
public class TrueFalseQuestion extends Question {

    private boolean correctAnswer;

    @PersistenceConstructor
    public TrueFalseQuestion(String id, String text, boolean correctAnswer) {
        super(id, text);
        this.correctAnswer = correctAnswer;
    }

    public boolean isCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(boolean correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    @Override
    public boolean checkAnswer(Object studentAnswer) {return false;}
}

