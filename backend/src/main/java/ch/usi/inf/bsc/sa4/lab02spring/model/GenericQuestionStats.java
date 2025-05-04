package ch.usi.inf.bsc.sa4.lab02spring.model;

public record GenericQuestionStats(
    int numberOfCorrectAnswersOfAllAttempts,
    int totalNumberOfAnswers,
    double averageCorrectAnswers,
    int howManyStudentsAnsweredThisCorrectly,
    double averageSuccessRate) {}
