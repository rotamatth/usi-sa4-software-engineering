package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Objects;
import org.springframework.data.annotation.PersistenceConstructor;

/** Represents a true/false question with a boolean correct answer. */
public class TrueFalseQuestion extends AbstractQuestion<Boolean, Boolean> {

  /**
   * Constructs a TrueFalseQuestion with the given prompt and correct answer.
   *
   * @param text the question text
   * @param correctAnswerValue the correct answer (true or false)
   */
  @PersistenceConstructor
  public TrueFalseQuestion(String text, boolean correctAnswerValue) {
    super(text, correctAnswerValue, QuestionType.TRUE_FALSE);
  }

  /**
   * Checks whether the student's answer matches the correct boolean value.
   *
   * @param studentAnswer the student's submitted answer
   * @return true if the answer is correct, false otherwise
   */
  @Override
  public boolean checkAnswer(Answer<Boolean, Boolean> studentAnswer) {
    return getCorrectAnswerValue().equals(studentAnswer.value());
  }
}
