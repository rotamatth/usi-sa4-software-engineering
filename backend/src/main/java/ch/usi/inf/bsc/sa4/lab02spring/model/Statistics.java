package ch.usi.inf.bsc.sa4.lab02spring.model;

public record Statistics(Integer total, int correct, int incorrect, int totalExercisesAssigned, double completionRate) {
    public Statistics newStats(
            Integer new_total,
            int new_correct,
            int new_incorrect,
            int new_totalExercisesAssigned,
            double new_completionRate
    ) {
        return new Statistics(new_total, new_correct, new_incorrect, new_totalExercisesAssigned, new_completionRate);
    }
}
