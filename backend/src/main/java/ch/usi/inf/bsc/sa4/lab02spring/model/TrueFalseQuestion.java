package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Objects;
import org.springframework.data.annotation.PersistenceConstructor;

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
