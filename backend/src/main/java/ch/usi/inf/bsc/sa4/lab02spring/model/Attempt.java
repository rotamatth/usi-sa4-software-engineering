package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "attempts")
public class Attempt {
    @Id
    private String attemptid;
    private String userid;
    private String exerciseid;
    private List<Answer> answers;
    private String status; // e.g. "in-progress", "solved", "failed"
    private String feedback;

    //Search an attempt
    @PersistenceConstructor
    public Attempt(String attemptid, String userid, String exerciseid, List<Answer> answers, String status, String feedback) {
        this.attemptid = attemptid;
        this.userid = userid;
        this.exerciseid = exerciseid;
        this.answers = answers;
        this.status = status;
        this.feedback = feedback;
    }

    //Create a new attempt
    public Attempt(String userid, String exerciseid, List<Answer> answers) {
        this.userid = userid;
        this.exerciseid = exerciseid;
        this.answers = answers;
        this.status = "in-progress";
        this.feedback = "";
    }
    public String getAttemptid() {
        return attemptid;
    }
    public String getUserid() {
        return userid;
    }
    public String getExerciseid() {
        return exerciseid;
    }
    public List<Answer> getAnswers() { return answers; }
    public String getStatus() {
        return status;
    }
    public String getFeedback() {
        return feedback;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * @return the number of answers in the attempt
     */
    public int numOfAnswers() {
        return answers.size();
    }

}
