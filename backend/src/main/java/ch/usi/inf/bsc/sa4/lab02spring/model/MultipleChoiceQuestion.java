package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.List;
import java.util.Set;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.springframework.data.annotation.PersistenceConstructor;

public class MultipleChoiceQuestion extends Question<Set<Integer>> {

    private List<String> options;         // E.g., ["A) Java", "B) Python", "C) C#", "D) JavaScript"]

    @PersistenceConstructor
    public MultipleChoiceQuestion(String id, String text, List<String> options, Set<Integer> correctAnswerValue, QuestionType QuestionType) {
        super(id, text, correctAnswerValue, QuestionType);
        this.options = options;
    }

    public List<String> getOptions() {return options;}

    @Override
    public boolean checkAnswer(Answer<Set<Integer>> studentAnswer) {
        return studentAnswer.value().equals(getCorrectAnswerValue());
    }

}

