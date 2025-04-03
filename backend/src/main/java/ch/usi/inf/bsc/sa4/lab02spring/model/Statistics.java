package ch.usi.inf.bsc.sa4.lab02spring.model;

public record Statistics(Integer total, Integer correct, Integer incorrect) {
    public Statistics newStats(Integer new_total, Integer new_correct, Integer new_incorrect){
        return new Statistics(new_total, new_correct, new_incorrect);
    }
}
