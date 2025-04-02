package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public interface Answer<T> {
    public T value();
    public QuestionType getQuestionType();

    /**
     * Convert the answer to an AnswerDTO.
     *
     * @return the answer dto
     */
    AnswerDTO getAnswerDTO();
}
