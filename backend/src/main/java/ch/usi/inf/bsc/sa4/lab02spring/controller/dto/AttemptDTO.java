package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Question;

import java.util.List;

public record AttemptDTO(String Attemptid, String userid, String exerciseid, List<Answer> answers, String status, String feedback) {

    public AttemptDTO(Attempt attempt) {
        this(attempt.getAttemptid(), attempt.getUserid(), attempt.getExerciseid(), attempt.getAnswers(), attempt.getStatus(), attempt.getFeedback());
    }

}

