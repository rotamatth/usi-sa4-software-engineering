package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.List;

public record CreateAttemptDTO(String userid, String exerciseid, List<AnswerDTO> answers) {}
