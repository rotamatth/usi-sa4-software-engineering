package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "questions")
public class ShortAnswerQuestion extends Question {

    private String correctAnswer;

    @PersistenceConstructor
    public ShortAnswerQuestion(String id, String text, String correctAnswer) {
        super(id, text);
        this.correctAnswer = correctAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    @Override
    public boolean checkAnswer(Object studentAnswer) {return false;
    }
}

