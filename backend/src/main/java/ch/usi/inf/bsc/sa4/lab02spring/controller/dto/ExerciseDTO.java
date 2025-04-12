package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Question;
import java.util.List;

public class ExerciseDTO extends ItemDTO {

  private final List<Question> questions;
  private boolean draft;
  private String topicid;

  public ExerciseDTO(Exercise exercise) {
    super(exercise);
    this.questions = exercise.getQuestions();
    this.draft = exercise.isDraft();
    this.topicid = exercise.getTopicid();
  }

  public List<Question> getQuestions() {
    return questions;
  }

  public boolean getDraft() {
    return draft;
  }

  public String getTopicid() {
    return topicid;
  }
}
