package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import java.util.Objects;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.springframework.data.mongodb.core.mapping.Document;


public class TrueFalseQuestion extends Question<Boolean> {

    @PersistenceConstructor
    public TrueFalseQuestion(String id, String text, boolean correctAnswerValue, QuestionType questionType) {
        super(id, text, correctAnswerValue, questionType);
    }

    @Override
    public boolean checkAnswer(Answer<Boolean> studentAnswer) {
        Objects.requireNonNull(studentAnswer, "Student answers should not be null");
        return studentAnswer.value().equals(getCorrectAnswerValue());
    }
}

