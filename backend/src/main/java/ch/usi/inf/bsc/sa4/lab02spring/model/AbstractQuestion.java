package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

/**
 * Abstract base class representing a generic question with a correct answer.
 *
 * @param <T> the type of the answer value
 * @param <R> the type of the answer data transfer object's value
 */
public abstract class AbstractQuestion<T, R> {

  /** The question prompt */
  private final String text;

  /** The correct answer */
  private final T correctAnswerValue;

  /** The type of the question */
  private final QuestionType questionType;

  /**
   * Constructs a new question.
   *
   * @param text the text or prompt of the question
   * @param correctAnswerValue the correct answer for the question
   * @param questionType the type of the question
   */
  protected AbstractQuestion(String text, T correctAnswerValue, QuestionType questionType) {
    this.text = text;
    this.correctAnswerValue = correctAnswerValue;
    this.questionType = questionType;
  }

  public String getText() {
    return text;
  }

  public T getCorrectAnswerValue() {
    return correctAnswerValue;
  }

  public QuestionType getQuestionType() {
    return questionType;
  }

  /**
   * Determines whether the provided answer is correct for this question.
   *
   * @param studentAnswer the answer provided by the student
   * @return true if the answer is correct, false otherwise
   * @spec.requires the provided answer is valid for this question
   */
  public abstract boolean checkAnswer(Answer<T, R> studentAnswer);

  /**
   * Validates whether the given answer matches the expected question type.
   *
   * @param answer the answer to check
   * @return true if the answer is of the correct type, false otherwise
   */
  public boolean isValidAnswer(Answer answer) {
    return questionType == answer.getQuestionType();
  }
}
