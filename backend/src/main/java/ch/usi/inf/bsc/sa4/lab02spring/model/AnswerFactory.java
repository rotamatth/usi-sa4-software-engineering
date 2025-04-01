package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;

import java.util.List;

public class AnswerFactory {

    /**
     * Creates an Answer object based on the provided AnswerDTO.
     *
     * @param answerDTO the AnswerDTO to convert
     * @return the corresponding Answer object
     * @throws IllegalArgumentException if the answer type is unknown
     */
    public static Answer createAnswer(AnswerDTO answerDTO) {
        if (answerDTO.answerType() == 1) {
            return new TrueFalseAnswer((Boolean) answerDTO.frontendValue());
        } else if (answerDTO.answerType() == 2) {
            return new ShortAnswer((String) answerDTO.frontendValue());
        } else if (answerDTO.answerType() == 3) {
            return new MultipleChoiceAnswer((List<Integer>) answerDTO.frontendValue());
        } else {
            throw new IllegalArgumentException("Unknown answer type: " + answerDTO.answerType());
        }
    }
}
