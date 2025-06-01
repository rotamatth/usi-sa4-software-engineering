package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents an exercise composed of multiple questions. Tracks draft status, topic association,
 * and validation logic for student attempts.
 */
@Document(collection = "exercises")
public class Exercise extends Item {

  /** Constant for 2 */
  private static final int TWO_CORRECT_ANSWERS = 2;

  /** Constant for 2 */
  private static final int HALF = 2;

  /** The list of questions in the exercise */
  private final List<VariableQuestion> questions;

  /** Indicates if the exercise is a draft */
  private boolean draft;

  /** The ID of a topic associated with the exercise */
  private String topicid;

  /** The statistics associated with the exercise */
  private ExerciseStatistic statistics;

  /** The time the exercise becomes available, if applicable */
  private Optional<LocalDateTime> startTime = Optional.empty();

  /** The time the exercise stops being available, if applicable */
  private Optional<LocalDateTime> endTime = Optional.empty();

  /** Constructor used by MongoDB to rehydrate the Exercise object from persisted data. */
  @PersistenceConstructor
  public Exercise(
      String id,
      String topicid,
      String title,
      String description,
      String icon,
      List<VariableQuestion> questions,
      ExerciseStatistic statistics,
      boolean draft) {
    super(id, title, description, icon);
    this.questions = new ArrayList<>(questions);
    this.draft = draft;
    this.topicid = topicid;
    this.statistics = statistics;
    this.startTime = Optional.empty();
    this.endTime = Optional.empty();
  }

  /**
   * Constructor for a new exercise with some initial data
   *
   * @param title title of the exercise
   * @param description description of the exercise
   * @param icon icon of the exercise
   * @param questions list of questions of the exercise
   */
  public Exercise(
      String title,
      String description,
      String icon,
      List<AbstractQuestion> questions,
      ExerciseStatistic statistics) {
    super(title, description, icon);
    this.questions = new ArrayList<>();
    for (final AbstractQuestion question : questions) {
      this.questions.add(new VariableQuestion(question));
    }
    this.draft = true;
    this.statistics = statistics;
    this.startTime = Optional.empty();
    this.endTime = Optional.empty();
  }

  /** Constructor for a new empty exercise. */
  public Exercise(String title, String description) {
    super(title, description, "");
    this.questions = new ArrayList<>();
    this.draft = true;
    this.startTime = Optional.empty();
    this.endTime = Optional.empty();
  }

  public ExerciseStatistic getStatistics() {
    return statistics;
  }

  public String getTopicid() {
    return topicid;
  }

  public void setTopicid(String topicid) {
    this.topicid = topicid;
  }

  /**
   * Sets the default statistics for the exercise.
   *
   * @spec.modifies this
   */
  public void setDefaultStatistics() {
    this.statistics = new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<>(), new HashSet<>());
  }

  public List<VariableQuestion> getQuestions() {
    return new ArrayList<>(questions);
  }

  /**
   * Validates and evaluates a student's attempt. Updates the attempt with a list of checked
   * answers.
   *
   * @param studentAttempt the attempt to check
   * @return true if all answers are correct, false otherwise
   * @spec.requires the attempt is valid for this exercise
   */
  public boolean checkAttempt(Attempt studentAttempt) {
    if (numOfQuestions() != studentAttempt.numOfAnswers()
        || numOfQuestions() != studentAttempt.getVariantsAnswered().size()) {
      return false;
    }

    final List<CheckedAnswer> checkedAnswers = new ArrayList<>();

    int countOfCorrectAnswers = 0;
    final int numberOfQuestions = numOfQuestions();

    for (int i = 0; i < numberOfQuestions; i++) {
      final VariableQuestion variableQuestion = questions.get(i);
      final Integer variantIndex = studentAttempt.getVariantsAnswered().get(i);
      final AbstractQuestion question = variableQuestion.getVariant(variantIndex);
      final Answer answer = studentAttempt.getAnswers().get(i);
      if (question.getQuestionType() == QuestionType.SHORT_ANSWER) {
        checkedAnswers.add(new CheckedAnswer(false, ""));
      } else {
        checkedAnswers.add(new CheckedAnswer(question.checkAnswer(answer), ""));
      }
    }
    studentAttempt.setCheckedAnswers(checkedAnswers);

    countOfCorrectAnswers = (int) checkedAnswers.stream().filter(CheckedAnswer::isCorrect).count();
    return determineStatus(countOfCorrectAnswers, numberOfQuestions);
  }

  /**
   * Determines the status of the exercise based on the number of correct answers.
   *
   * @param correctAnswersNumber the number of correct answers
   * @param numberOfQuestions the total number of questions
   * @return true if the exercise is successful, false otherwise
   */
  public boolean determineStatus(int correctAnswersNumber, int numberOfQuestions) {
    return switch (correctAnswersNumber) {
      case 0 -> false;
      case 1 -> correctAnswersNumber == numberOfQuestions;
      case TWO_CORRECT_ANSWERS -> correctAnswersNumber >= numberOfQuestions - 1;
      default -> correctAnswersNumber >= numberOfQuestions / HALF + 1;
    };
  }

  /**
   * Validates whether the given attempt has the right number and type of answers.
   *
   * @param studentAttempt the attempt to validate
   * @return true if the attempt is valid for this exercise
   */
  public boolean isValidAttempt(Attempt studentAttempt) {
    if (numOfQuestions() != studentAttempt.numOfAnswers()
        || numOfQuestions() != studentAttempt.getVariantsAnswered().size()) {
      return false;
    }
    for (int i = 0; i < numOfQuestions(); i++) {
      final VariableQuestion question = questions.get(i);
      final Answer answer = studentAttempt.getAnswers().get(i);
      final Integer variantIndex = studentAttempt.getVariantsAnswered().get(i);

      if (!question.isValidAnswer(answer) || !question.isValidVariantIndex(variantIndex)) {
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
   * @return true if the exercise is currently a draft
   */
  public boolean isDraft() {
    return draft;
  }

  /**
   * Finalizes the exercise, preventing further modifications.
   *
   * @spec.modifies this
   */
  public void closeDraftMode() {
    this.draft = false;
  }

  /**
   * Checks if the provided index is valid for the question list.
   *
   * @param index index to validate
   * @return true if index is within range
   */
  public boolean isValidQuestionIndex(Integer index) {
    if (index == null) {
      return false;
    }
    return index >= 0 && index < questions.size();
  }

  /**
   * Swaps two questions within the exercise.
   *
   * @param first index of the first question
   * @param second index of the second question
   * @spec.modifies this
   * @spec.requires isValidQuestionIndex(first)
   * @spec.requires isValidQuestionIndex(second)
   * @spec.requires isDraft()
   */
  public void swapQuestions(Integer first, Integer second) {
    final VariableQuestion temp = questions.get(first);
    questions.set(first, questions.get(second));
    questions.set(second, temp);
  }

  /**
   * Deletes a question by index. Does nothing if the index is invalid.
   *
   * @param questionIndex index of the question to remove
   * @spec.modifies this
   * @spec.requires isDraft()
   */
  public void deleteQuestion(int questionIndex) {
    if (isValidQuestionIndex(questionIndex)) {
      questions.remove(questionIndex);
    }
  }

  /**
   * Adds a new question to the exercise.
   *
   * @param newQuestion the question to add
   * @spec.modifies this
   * @spec.requires isDraft()
   */
  public void addQuestion(AbstractQuestion newQuestion) {
    questions.add(new VariableQuestion(newQuestion));
  }

  /**
   * Updates the exercise statistics.
   *
   * @param statistics the new statistics to set
   * @spec.modifies this
   */
  public void updateStats(ExerciseStatistic statistics) {
    this.statistics = statistics;
  }

  /**
   * Gets the variants of the questions based on the provided indices.
   *
   * @param variantsAnswered a list of indices representing the selected variants
   * @return a list of questions corresponding to the selected variants
   * @spec.requires the list of indices is valid for this exercise
   */
  public List<AbstractQuestion> getVariants(List<Integer> variantsAnswered) {
    final List<AbstractQuestion> variants = new ArrayList<>();
    for (int i = 0; i < variantsAnswered.size(); i++) {
      variants.add(questions.get(i).getVariant(variantsAnswered.get(i)));
    }
    return variants;
  }

  /**
   * Adds a new variant of a question to the exercise.
   *
   * @param newQuestion the question to add as a variant of an existing question
   * @param questionIndex the index of the question to which the variant belongs
   * @return true if the variant was added successfully added, false otherwise
   * @spec.modifies this
   * @spec.requires isDraft()
   */
  public boolean addVariant(AbstractQuestion newQuestion, Integer questionIndex) {
    // check that the index is valid and that the new question has the same type as the original
    if (isValidQuestionIndex(questionIndex)
        && questions.get(questionIndex).getQuestionType() == newQuestion.getQuestionType()) {
      // add the new question as a variant
      questions.get(questionIndex).addVariant(newQuestion);
      return true;
    } else {
      return false;
    }
  }

  /**
   * Checks if the given variant index is valid for the question at question index.
   *
   * @param questionIndex the index of the question
   * @param variantIndex the index of the variant
   * @return true if the variant index is valid for the given question index
   */
  public boolean isValidVariantIndex(int questionIndex, Integer variantIndex) {
    if (isValidQuestionIndex(questionIndex)) {
      return questions.get(questionIndex).isValidVariantIndex(variantIndex);
    }
    return false;
  }

  /**
   * Deletes a variant of a question. Does nothing if the indices are invalid.
   *
   * @param questionIndex the index of the question
   * @param variantIndex the index of the variant to delete
   * @spec.modifies this
   * @spec.requires isDraft()
   */
  public boolean removeVariant(int questionIndex, Integer variantIndex) {
    if (canRemoveVariant(questionIndex, variantIndex)) {
      questions.get(questionIndex).removeVariant(variantIndex);
      return true;
    }
    return false;
  }

  /**
   * Checks if a variant can be removed from a question.
   *
   * @param questionIndex the index of the question
   * @param variantIndex the index of the variant to check
   * @return true if the variant can be removed, false otherwise
   */
  public boolean canRemoveVariant(int questionIndex, Integer variantIndex) {
    if (isValidQuestionIndex(questionIndex)) {
      return questions.get(questionIndex).canRemoveVariant(variantIndex);
    }
    return false;
  }

  /**
   * Sets the common text for a question at the specified index if the index is valid.
   *
   * @param questionIndex the index of the question
   * @param commonText the common text to set
   * @spec.modifies this
   * @spec.requires isDraft()
   */
  public void setCommonText(int questionIndex, String commonText) {
    if (isValidQuestionIndex(questionIndex)) {
      questions.get(questionIndex).setCommonText(commonText);
    }
  }

  /**
   * Sets the start time for the exercise
   *
   * @param startTime the start time
   */
  public void setStartTime(LocalDateTime startTime) {
    this.startTime = Optional.ofNullable(startTime);
  }

  /**
   * Sets the end time for the exercise
   *
   * @param endTime the end time
   */
  public void setEndTime(LocalDateTime endTime) {
    this.endTime = Optional.ofNullable(endTime);
  }

  /**
   * Gets the start time of the exercise
   *
   * @return Optional containing the start time
   */
  public Optional<LocalDateTime> getStartTime() {
    return startTime;
  }

  /**
   * Gets the end time of the exercise
   *
   * @return Optional containing the end time
   */
  public Optional<LocalDateTime> getEndTime() {
    return endTime;
  }

  /**
   * Checks if the exercise is available at the specified time
   *
   * @param currentTime the time to check availability for
   * @return true if the exercise is available at the specified time, false otherwise
   */
  public boolean isAvailable(LocalDateTime currentTime) {
    if (startTime.isPresent() && currentTime.isBefore(startTime.get())) {
      return false;
    }
    if (endTime.isPresent() && currentTime.isAfter(endTime.get())) {
      return false;
    }
    return true;
  }
}
