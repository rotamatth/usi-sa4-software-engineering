package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.Set;
import java.util.stream.Collectors;

public class ShortQuestion extends Question<Set<String>> {

  public ShortQuestion(String text, Set<String> requiredKeywords) {
    super(
        text,
        requiredKeywords.stream().map(String::toLowerCase).collect(Collectors.toSet()),
        QuestionType.SHORT_ANSWER);
  }

  @Override
  public boolean checkAnswer(Answer<Set<String>> studentAnswer) {
    return studentAnswer.value().containsAll(getCorrectAnswerValue());
  }
}
