package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;

public record AttemptDTO(String Attemptid, String userid, String exerciseid, String content, String status, String feedback) {

    public AttemptDTO(Attempt attempt) {
        this(attempt.getAttemptid(), attempt.getUserid(), attempt.getExerciseid(), attempt.getContent(), attempt.getStatus(), attempt.getFeedback());
    }

}