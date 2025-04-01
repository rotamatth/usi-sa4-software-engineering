package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;

public record TrueFalseAnswer(Boolean value) implements Answer<Boolean> {

    public AnswerDTO getAnswerDTO() {
        return new AnswerDTO(this.value, 1);
    }
}
