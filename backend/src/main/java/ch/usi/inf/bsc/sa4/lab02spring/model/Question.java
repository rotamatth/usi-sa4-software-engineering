package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public abstract class Question<T> {

    private String text; // The question prompt
    private T correctAnswerValue; // The correct answer
    private final QuestionType questionType;

    public Question(String text, T correctAnswerValue, QuestionType questionType) {
        this.text = text;
        this.correctAnswerValue = correctAnswerValue;
        this.questionType = questionType;
    }

    public String getText() {return text;}
    public T getCorrectAnswerValue() {return correctAnswerValue;}
    public QuestionType getQuestionType() {return questionType;}

    /**
     * Returns whether the provided answer is correct for this question
     *
     * @param studentAnswer the answer provided by the student
     * @return true if the answer is correct, false otherwise
     * @spec.requires the provided answer is valid for this question
     */
    public abstract boolean checkAnswer(Answer<T> studentAnswer);

    /**
     * Returns whether the provided answer is valid for this question
     *
     * @param answer the answer to check
     * @return true if the answer is valid, false otherwise
     */
    public boolean isValidAnswer(Answer answer) {
        return questionType == answer.getQuestionType();
    }
}
