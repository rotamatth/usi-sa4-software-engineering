package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Question;

import java.util.List;

public class AttemptDTO {
    private String attemptid;
    private String userid;
    private String exerciseid;
    private List<Answer> answers;
    private String status; // e.g. "in-progress", "solved", "failed"
    private String feedback;

    public AttemptDTO(Attempt attempt) {
        this.attemptid = attempt.getAttemptid();
        this.userid = attempt.getUserid();
        this.exerciseid = attempt.getExerciseid();
        this.answers = attempt.getAnswers();
        this.status = attempt.getStatus();
        this.feedback = attempt.getFeedback();
    }

}
