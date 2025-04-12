package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "exercises")
public class Exercise extends Item {

  private List<Question> questions;
  private boolean draft;
  private String topicid;

  @PersistenceConstructor
  public Exercise(
      String id,
      String topicid,
      String title,
      String description,
      String icon,
      List<Question> questions,
      boolean draft) {
    super(id, title, description, icon);
    this.questions = questions;
    this.draft = draft;
    this.topicid = topicid;
  }

  /**
   * Constructor for a new exercise with some initial data
   *
   * @param title title of the exercise
   * @param description description of the exercise
   * @param icon icon of the exercise
   * @param questions list of questions of the exercise
   */
  public Exercise(String title, String description, String icon, List<Question> questions) {
    super(title, description, icon);
    this.questions = questions;
    this.draft = true;
  }

  /** Constructor for a new empty exercise */
  public Exercise(String title, String description) {
    super(title, description, "");
    this.questions = new ArrayList<>();
    this.draft = true;
  }

  public String getTopicid() {
    return topicid;
  }

  public void setTopicid(String topicid) {
    this.topicid = topicid;
  }

  public List<Question> getQuestions() {
    return questions;
  }

  /**
   * Returns whether the student attempt is fully correct, i.e. all answers are correct
   *
   * @param studentAttempt the attempt to check
   * @return true if the attempt is correct, false otherwise
   * @spec.requires the attempt is valid for this exercise, i.e.
   *     exercise.isValidAttempt(studentAttempt)
   */
  public boolean checkAttempt(Attempt studentAttempt) {
    if (numOfQuestions() != studentAttempt.numOfAnswers()) {
      return false;
    }

    // Having a new list of booleans that starts empty ensures that the checkedAnswers list is
    // always of the same size as the number of answers
    // Threre will never be a case of duplicating the size of the list. Furthermore, the method
    // checkAttempt is called once and only once from one place, so it can't be the case any ways
    List<Boolean> checkedAnswers = new ArrayList<>();

    for (int i = 0; i < numOfQuestions(); i++) {
      Question question = questions.get(i);
      Answer answer = studentAttempt.getAnswers().get(i);
      checkedAnswers.add(question.checkAnswer(answer));
    }

    studentAttempt.setCheckedAnswers(checkedAnswers);

    return checkedAnswers.stream().allMatch(b -> b);
  }

  /**
   * Returns whether the provided attempt is valid, i.e. contains the right number of answers and
   * the answers are valid for respective questions
   */
  public boolean isValidAttempt(Attempt studentAttempt) {
    if (numOfQuestions() != studentAttempt.numOfAnswers()) {
      return false;
    }
    for (int i = 0; i < numOfQuestions(); i++) {
      Question question = questions.get(i);
      Answer answer = studentAttempt.getAnswers().get(i);
      if (!question.isValidAnswer(answer)) {
        return false;
      }
    }
    return true;
  }

  /**
   * @return the number of questions in the exercise
   */
  public int numOfQuestions() {
    return questions.size();
  }

  /**
   * @return whether the exercise is a draft
   */
  public boolean isDraft() {
    return draft;
  }

  /**
   * Finalizes the exercise, i.e. makes it not a draft so it cannot be modified anymore
   *
   * @spec.modifies this
   */
  public void closeDraftMode() {
    this.draft = false;
  }

  /**
   * Returns whether the given index is valid index of a question in the exercise
   *
   * @param index the index to check
   * @return true if the index is valid, false otherwise
   */
  public boolean isValidQuestionIndex(Integer index) {
    return index >= 0 && index < questions.size();
  }

  /**
   * Swaps two questions in the exercise
   *
   * @param first the index of the first question
   * @param second the index of the second question
   * @spec.modifies this
   * @spec.requires isValidQuestionIndex(first) and isValidQuestionIndex(second) and isDraft()
   */
  public void swapQuestions(Integer first, Integer second) {
    Question temp = questions.get(first);
    questions.set(first, questions.get(second));
    questions.set(second, temp);
  }

  /**
   * Deletes a question from the exercise. If the provided index is invalid, does nothing.
   *
   * @param questionIndex the index of the question to delete
   * @spec.modifies this
   */
  public void deleteQuestion(int questionIndex) {
    if (isValidQuestionIndex(questionIndex)) {
      questions.remove(questionIndex);
    }
  }
}
