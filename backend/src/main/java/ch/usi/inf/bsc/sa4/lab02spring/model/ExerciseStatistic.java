package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.List;

public record ExerciseStatistic(
        Integer totalStudent, int correctAttempt, int NoStudentAttempted ,double averageGrade, List<String> studentNames) {

    public static ExerciseStatistic newStats(
            Integer newTotalStudent,
            int newCorrectAttempt,
            int newNoStudentAttempted,
            double newAverageGrade,
            List<String> newStudentNames){
        return new ExerciseStatistic(
                newTotalStudent, newCorrectAttempt, newNoStudentAttempted, newAverageGrade, newStudentNames);
    }
}


