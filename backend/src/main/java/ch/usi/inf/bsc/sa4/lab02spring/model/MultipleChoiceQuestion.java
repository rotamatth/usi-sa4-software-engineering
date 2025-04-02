package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.List;
import java.util.Set;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public class MultipleChoiceQuestion extends Question<Set<Integer>> {

    private List<String> options;         // E.g., ["A) Java", "B) Python", "C) C#", "D) JavaScript"]

    /**
     * Constructor for MultipleChoiceQuestion.
     *
     * @param text the question text
     * @param options the list of options
     * @param correctAnswerValue the set of correct answer values (indices of the correct options)
     * @spec.requires correctAnswerValue contains only valid indices of the options list
     */
    public MultipleChoiceQuestion(String text, List<String> options, Set<Integer> correctAnswerValue) {
        super(text, correctAnswerValue, QuestionType.MULTIPLE_CHOICE);
        this.options = options;
    }

    public List<String> getOptions() {return options;}

    @Override
    public boolean checkAnswer(Answer<Set<Integer>> studentAnswer) {
        return studentAnswer.value().equals(getCorrectAnswerValue());
    }

}

