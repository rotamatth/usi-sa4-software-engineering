package ch.usi.inf.bsc.sa4.lab02spring.model;
import org.springframework.data.annotation.PersistenceConstructor;

public class Stats {

    private int totalAttempts;
    private int totalSuccess;
    private int totalScore;

    @PersistenceConstructor
    public Stats(){
        this .totalAttempts = 0;
        this .totalSuccess = 0;
        this .totalScore = 0;
    }

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public int getTotalSuccess() {
        return totalSuccess;
    }

    public int getTotalScore() {
        return totalScore;
    }


}
