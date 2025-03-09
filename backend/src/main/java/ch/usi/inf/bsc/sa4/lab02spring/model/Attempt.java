package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection = "attempts")

public class Attempt {
    @Id
    private String Attemptid;
    private String userid;
    private String exerciseid;
    private String content;
    private String status; // e.g. "in-progress", "solved", "failed"
    private String feedback;

    //Search an attempt
    @PersistenceConstructor
    public Attempt(String Attemptid, String userid, String exerciseid, String content, String status, String feedback) {
        this.Attemptid = Attemptid;
        this.userid = userid;
        this.exerciseid = exerciseid;
        this.content = content;
        this.status = status;
        this.feedback = feedback;
    }

    //Create a new attempt
    public Attempt(String userid, String exerciseid, String content) {
        this.userid = userid;
        this.exerciseid = exerciseid;
        this.content = content;
        this.status = "in-progress";
        this.feedback = "";
    }
    public String getAttemptid() {
        return Attemptid;
    }
    public String getUserid() {
        return userid;
    }
    public String getExerciseid() {
        return exerciseid;
    }
    public String getContent() {
        return content;
    }
    public String getStatus() {
        return status;
    }
    public String getFeedback() {
        return feedback;
    }

}
