package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

import java.util.Set;

public record CreateShortAnswerQuestionDTO(String id, String text, Set<String> correctAnswerValue, QuestionType questionType) {
}
