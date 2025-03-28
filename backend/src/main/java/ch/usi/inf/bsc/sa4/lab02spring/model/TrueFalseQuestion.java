package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import java.util.Objects;
public class TrueFalseQuestion extends Question<Boolean> {

    @PersistenceConstructor
    public TrueFalseQuestion(String id, String text, boolean correctAnswerValue) {
        super(id, text, correctAnswerValue);
    }

    @Override
    public boolean checkAnswer(Answer<Boolean> studentAnswer) {
        Objects.requireNonNull(studentAnswer, "Student answers should not be null");
        return studentAnswer.value().equals(getCorrectAnswerValue());
    }
}

