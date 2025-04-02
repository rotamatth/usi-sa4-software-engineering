package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;

public interface Answer<T> {
    public T value();

    /**
     * Convert the answer to an AnswerDTO.
     *
     * @return the answer dto
     */
    AnswerDTO getAnswerDTO();
}
