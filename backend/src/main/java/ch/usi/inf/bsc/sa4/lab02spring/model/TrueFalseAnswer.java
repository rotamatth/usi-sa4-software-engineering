package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public record TrueFalseAnswer(Boolean value) implements Answer<Boolean> {

    public QuestionType getQuestionType() {
        return QuestionType.TRUE_FALSE;
    }

    public AnswerDTO getAnswerDTO() {
        return new AnswerDTO(this.value, QuestionType.TRUE_FALSE);
    }
}
