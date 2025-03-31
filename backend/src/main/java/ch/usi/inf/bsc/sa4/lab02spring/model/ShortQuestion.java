package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Set;

public class ShortQuestion extends Question<Set<String>> {

    @PersistenceConstructor
    public ShortQuestion(String id, String text, Set<String> correctAnswerValue, QuestionType QuestionType) {
        super(id, text, correctAnswerValue, QuestionType);
    }

    @Override
    public boolean checkAnswer(Answer<Set<String>> studentAnswer) {
        return studentAnswer.value().containsAll(getCorrectAnswerValue());
    }
}

