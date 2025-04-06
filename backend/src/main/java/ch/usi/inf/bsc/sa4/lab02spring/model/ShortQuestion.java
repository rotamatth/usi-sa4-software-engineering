package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Set;

public class ShortQuestion extends Question<Set<String>> {

    public ShortQuestion(String text, Set<String> correctAnswerValue) {
        super(text, correctAnswerValue, QuestionType.SHORT_ANSWER);
    }

    @Override
    public boolean checkAnswer(Answer<Set<String>> studentAnswer) {
        return studentAnswer.value().containsAll(getCorrectAnswerValue());
    }
}

