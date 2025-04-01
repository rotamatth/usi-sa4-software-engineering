package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public record AnswerDTO<T>(T frontendValue, QuestionType questionType) {

    public AnswerDTO(T frontendValue, QuestionType questionType) {
        this.frontendValue = frontendValue;
        this.questionType = questionType;
    }

}
