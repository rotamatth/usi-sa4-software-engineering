package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import java.util.Objects;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.springframework.data.mongodb.core.mapping.Document;


public class TrueFalseQuestion extends Question<Boolean> {

    @PersistenceConstructor
    public TrueFalseQuestion(String text, boolean correctAnswerValue) {
        super(text, correctAnswerValue, QuestionType.TRUE_FALSE);
    }

    @Override
    public boolean checkAnswer(Answer<Boolean> studentAnswer) {
        Objects.requireNonNull(studentAnswer, "Student answers should not be null");
        return studentAnswer.value().equals(getCorrectAnswerValue());
    }
}

