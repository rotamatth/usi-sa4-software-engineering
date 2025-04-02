package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.Set;

public record CreateShortAnswerQuestionDTO(String text, Set<String> requiredKeywords) {
}
