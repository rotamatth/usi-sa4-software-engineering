package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;

public class TrueFalseQuestion extends Question<Boolean> {

    @PersistenceConstructor
    public TrueFalseQuestion(String id, String text, boolean correctAnswerValue) {
        super(id, text, correctAnswerValue);
    }

    @Override
    public boolean checkAnswer(Answer<Boolean> studentAnswer) {
        return studentAnswer.value().equals(getCorrectAnswerValue());
    }
}

