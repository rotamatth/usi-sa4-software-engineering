package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public record CreateTrueFalseQuestionDTO(String id, String text, boolean correctAnswerValue, QuestionType questionType) {

}
