package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.CheckedAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.ExerciseStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.GenericQuestionStats;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.TopicStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for calculating and updating user statistics such as number of
 * attempts, correct/incorrect exercises, and completion rate.
 */
@Service
public class StatisticService {
  /** Constant representing 100 for percentage calculations */
  private static final int PERCERNTAGE = 100;

  /** Repository for managing user data persistence */
  private final UserRepository userRepository;

  /** Service for managing exercise-related operations */
  private final ExerciseService exerciseService;

  /** Service for managing user-related operations */
  private final UserService userService;

  /** Service for managing attempt-related operations */
  private final AttemptService attemptService;

  /** Repository for managing exercise data persistence */
  private final ExerciseRepository exerciseRepository;

  /** Service for managing topic-related operations */
  private final TopicService topicService;

  /**
   * Constructs a new StatisticService with the specified dependencies.
   *
   * @param exerciseService the service for managing exercise-related operations
   * @param userService the service for managing user-related operations
   * @param attemptService the service for managing attempt-related operations
   * @param userRepository the repository for managing user data persistence
   * @param exerciseRepository the repository for managing exercise data persistence
   */
  @Autowired
  public StatisticService(
      ExerciseService exerciseService,
      UserService userService,
      AttemptService attemptService,
      UserRepository userRepository,
      ExerciseRepository exerciseRepository,
      TopicService topicService) {
    this.userRepository = userRepository;
    this.exerciseService = exerciseService;
    this.userService = userService;
    this.attemptService = attemptService;
    this.exerciseRepository = exerciseRepository;
    this.topicService = topicService;
  }

  /**
   * Updates the statistics for a user with the given ID. Computes total attempts, correct and
   * incorrect exercises, and completion rate.
   *
   * @param id the ID of the user whose statistics are to be updated
   * @return the updated User object if found, null otherwise
   */
  public User updateStatistics(String id) {
    final Optional<User> user = userService.getById(id);
    if (!user.isPresent()) {
      return null;
    }
    final User userObject = user.get();

    // Number of total attempts
    final int totalAttempts = attemptService.getByUserId(userObject.getId()).size();

    // Number correct Exercises
    final int correctExercises = exerciseService.getCompletedExercise(userObject.getId()).size();

    final int incorrectExercises = totalAttempts - correctExercises;

    final int totalExercisesAssigned = exerciseService.getAllExercises().size();
    // Total number of exercises assigned to the user (currently assumes all exercises apply)
    double completionRate = 0.0;
    if (totalExercisesAssigned > 0) {
      completionRate = ((double) correctExercises / totalExercisesAssigned * PERCERNTAGE);
    }

    userObject.updateStats(
        Statistics.newStats(
            totalAttempts,
            correctExercises,
            incorrectExercises,
            totalExercisesAssigned,
            completionRate));
    this.userRepository.save(userObject);
    return userObject;
  }

  /**
   * Updates the statistics for an exercise with the given ID. Computes total students that have
   * attempted, solved, average grade, and names of students that passed.
   *
   * @param eid the ID of the exercise whose statistics are to be updated
   */
  public void updateExerciseStatistics(String eid) {
    final Integer correctAttempts = attemptService.getAllCorrectAttemptsPerExercise(eid);

    final Set<String> uidOfStudentsThatHaveSolved = attemptService.getUidsOfSolvedStudents(eid);
    final List<String> userNamesThatPassed =
        attemptService.getUserNamesPassed(uidOfStudentsThatHaveSolved);

    final int totalStudentsThatHaveAttempted = attemptService.getAllUserThatAttempted(eid).size();
    final int totalStudentsThatHaveSolved = uidOfStudentsThatHaveSolved.size();
    final double averageGradeExercise = attemptService.getAverageGrade(eid);

    final Optional<Exercise> exercise = exerciseService.getExercise(eid);
    if (exercise.isPresent()) {
      final Exercise exerciseObject = exercise.get();
      exerciseObject.updateStats(
          ExerciseStatistic.newStats(
              totalStudentsThatHaveSolved,
              correctAttempts,
              totalStudentsThatHaveAttempted,
              averageGradeExercise,
              userNamesThatPassed,
              uidOfStudentsThatHaveSolved));
      this.exerciseRepository.save(exerciseObject);
    }
  }

  /**
   * Get statistics for a specific topic.
   *
   * @param topicId the topic for which statistics are to be retrieved
   * @return a TopicStatistic object containing the statistics for the specified topic
   */
  public TopicStatistic getTopicStatistics(String topicId) {
    final List<Exercise> exercises = topicService.getAllExercisesNotDraft(topicId);

    if (exercises.isEmpty()) {
      return new TopicStatistic(0.0);
    } else {
      double averageGradesSummed = 0.0;
      for (final Exercise exercise : exercises) {
        final double averageGrade = exercise.getStatistics().averageGrade();
        averageGradesSummed += averageGrade;
      }

      return new TopicStatistic(averageGradesSummed / exercises.size());
    }
  }

  /**
   * Get the number of correct answers per question for a specific exercise.
   *
   * @param checkedAnswers the list of correct/incorrect answers
   * @param eid the exercise ID
   * @return a list containing the number of correct answers for each question
   */
  public List<Integer> getNumberOfCorrectAnswersPerQuestion(
      List<List<CheckedAnswer>> checkedAnswers, String eid) {
    if (checkedAnswers == null || checkedAnswers.isEmpty()) {
      return Collections.emptyList();
    }
    final int numberOfQuestions = checkedAnswers.getFirst().size();
    final Set<String> uidOfStudentsThatHaveAttempted = attemptService.getAllUserThatAttempted(eid);
    final List<Attempt> attempts = attemptService.getAttemptsByExerciseId(eid);

    final Map<String, List<CheckedAnswer>> mergedAnswersByUser =
        mergeAnswersByUser(uidOfStudentsThatHaveAttempted, attempts, numberOfQuestions);

    return calculateCorrectAnswersPerQuestion(mergedAnswersByUser, numberOfQuestions);
  }

  /**
   * Merges the answers of all users into a single map, where each key is a user ID and the value is
   * a list of boolean values representing the answers.
   *
   * @param userIds the set of user IDs
   * @param attempts the list of attempts
   * @param numberOfQuestions the number of questions in the exercise
   * @return a map containing merged answers by user
   */
  private static Map<String, List<CheckedAnswer>> mergeAnswersByUser(
      Set<String> userIds, List<Attempt> attempts, int numberOfQuestions) {
    final Map<String, List<CheckedAnswer>> mergedAnswersByUser = new HashMap<>();
    for (final String uid : userIds) {
      mergedAnswersByUser.putIfAbsent(
          uid,
          new ArrayList<>(Collections.nCopies(numberOfQuestions, new CheckedAnswer(false, ""))));
      mergeUserAttempts(uid, attempts, mergedAnswersByUser, numberOfQuestions);
    }
    return mergedAnswersByUser;
  }

  /**
   * Merges the attempts of a specific user into the merged answers map.
   *
   * @param uid the user ID
   * @param attempts the list of attempts
   * @param mergedAnswersByUser the map containing merged answers by user
   * @param numberOfQuestions the number of questions in the exercise
   */
  private static void mergeUserAttempts(
      String uid,
      List<Attempt> attempts,
      Map<String, List<CheckedAnswer>> mergedAnswersByUser,
      int numberOfQuestions) {
    for (final Attempt attempt : attempts) {
      if (attempt.getUserid().equals(uid)) {
        final List<CheckedAnswer> checkedAnswersList = attempt.getCheckedAnswers();
        updateMergedAnswers(mergedAnswersByUser.get(uid), checkedAnswersList);
      }
    }
  }

  /**
   * Updates the merged answers list with the checked answers from a specific attempt.
   *
   * @param mergedAnswers the list of merged answers
   * @param checkedAnswersList the list of checked answers from a specific attempt
   */
  private static void updateMergedAnswers(
      List<CheckedAnswer> mergedAnswers, List<CheckedAnswer> checkedAnswersList) {
    for (int i = 0; i < checkedAnswersList.size(); i++) {
      if (checkedAnswersList.get(i).getCorrectness()) {
        mergedAnswers.set(
            i, new CheckedAnswer(true, checkedAnswersList.get(i).getAiThoughtProcess()));
      }
    }
  }

  /**
   * Calculate the number of correct answers per question.
   *
   * @param mergedAnswersByUser the map containing merged answers by user
   * @param numberOfQuestions the number of questions in the exercise
   * @return a list containing the number of correct answers for each question
   */
  private static List<Integer> calculateCorrectAnswersPerQuestion(
      Map<String, List<CheckedAnswer>> mergedAnswersByUser, int numberOfQuestions) {
    final List<Integer> correctAnswersPerQuestion =
        new ArrayList<>(Collections.nCopies(numberOfQuestions, 0));
    for (final List<CheckedAnswer> mergedAns : mergedAnswersByUser.values()) {
      for (int i = 0; i < numberOfQuestions; i++) {
        if (mergedAns.get(i).getCorrectness()) {
          correctAnswersPerQuestion.set(i, correctAnswersPerQuestion.get(i) + 1);
        }
      }
    }
    return correctAnswersPerQuestion;
  }

  /**
   * Calculate the individual question stats
   *
   * @param checkedAnswers the list of correct/incorrect answers
   * @param index the question number
   */
  public GenericQuestionStats getStatsAtIndex(
      Collection<List<CheckedAnswer>> checkedAnswers,
      int index,
      int correctAnswersNumber,
      String eid) {
    int correct = 0;
    final int total = checkedAnswers.size();
    final int numberOfStudentsThatHaveAttempted =
        attemptService.getAllUserThatAttempted(eid).size();
    for (final List<CheckedAnswer> checkedAnswersList : checkedAnswers) {
      if (checkedAnswersList.get(index).getCorrectness()) {
        correct++;
      }
    }

    final double genericPercentage = (double) correct / total * PERCERNTAGE;
    final double successRate =
        (double) correctAnswersNumber / numberOfStudentsThatHaveAttempted * PERCERNTAGE;
    return new GenericQuestionStats(
        correct, total, genericPercentage, correctAnswersNumber, successRate);
  }

  /**
   * Get statistics for a specific exercise.
   *
   * @param eid the exercise for which statistics are to be retrieved
   * @return a QuestionStats object containing the statistics for the specified exercise
   */
  public List<GenericQuestionStats> getQuestionStatistics(String eid) {
    final Optional<Exercise> exercise = exerciseService.getExercise(eid);
    if (exercise.isPresent()) {

      final List<List<CheckedAnswer>> checkedAnswersList =
          attemptService.getListCheckedAnswers(eid);
      if (checkedAnswersList == null || checkedAnswersList.isEmpty()) {
        return Collections.singletonList(new GenericQuestionStats(0, 0, 0.0, 0, 0.0));
      }

      List<Integer> correctAnswersPerQuestion =
          getNumberOfCorrectAnswersPerQuestion(checkedAnswersList, eid);

      if (correctAnswersPerQuestion == null || correctAnswersPerQuestion.isEmpty()) {
        correctAnswersPerQuestion = Collections.emptyList();
      }
      final Exercise exerciseObject = exercise.get();
      final List<AbstractQuestion> questions = exerciseObject.getOriginalQuestions();
      final int numberOfQuestions = questions.size();
      if (correctAnswersPerQuestion.size() != numberOfQuestions) {
        correctAnswersPerQuestion = new ArrayList<>(Collections.nCopies(numberOfQuestions, 0));
      }

      final List<GenericQuestionStats> genericQuestionStats = new ArrayList<>();
      for (int i = 0; i < numberOfQuestions; i++) {
        genericQuestionStats.add(
            getStatsAtIndex(checkedAnswersList, i, correctAnswersPerQuestion.get(i), eid));
      }
      return genericQuestionStats;

    } else {
      return Collections.emptyList();
    }
  }
}
