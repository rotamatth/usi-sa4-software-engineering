package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;

import java.util.List;

public record CreateAttemptDTO(String userid, String exerciseid, List<Answer> answers) {
}

