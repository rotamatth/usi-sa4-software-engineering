package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO used to request the swap of two questions by their positions or indices.
 *
 * @param first the index or ID of the first question
 * @param second the index or ID of the second question
 */
public record SwapQuestionsDTO(Integer first, Integer second) {}
