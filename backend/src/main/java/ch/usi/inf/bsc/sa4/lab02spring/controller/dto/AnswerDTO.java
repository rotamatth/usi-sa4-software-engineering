package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

/**
 * Data Transfer Object representing an answer.
 *
 * @param frontendValue the value coming from the frontend (generic type)
 * @param questionType the type of question associated with the answer
 * @param <T> the type of the value coming from the frontend
 */
public record AnswerDTO<T>(T frontendValue, QuestionType questionType) {}
