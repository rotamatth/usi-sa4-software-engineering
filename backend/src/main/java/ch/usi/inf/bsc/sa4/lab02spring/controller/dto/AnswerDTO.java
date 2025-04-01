package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public record AnswerDTO<T>(T frontendValue, Integer answerType) {

    public AnswerDTO(T frontendValue, Integer answerType) {
        this.frontendValue = frontendValue;
        this.answerType = answerType; // 1 for TrueFalse, 2 for ShortAnswer, 3 for MultipleChoice
    }

}
