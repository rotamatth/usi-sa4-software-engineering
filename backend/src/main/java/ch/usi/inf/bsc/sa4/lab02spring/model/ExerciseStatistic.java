package ch.usi.inf.bsc.sa4.lab02spring.model;

public record ExerciseStatistic(
        Integer totalStudent, int correctAttempt) {

    public static ExerciseStatistic newStats(
            Integer newtotalStudent,
            int newcorrectAttempt) {
        return new ExerciseStatistic(
                newtotalStudent, newcorrectAttempt);
    }
}


