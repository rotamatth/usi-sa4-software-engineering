package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO for creating a new short-answer question.
 *
 * @param text the question text
 * @param requiredKeywords the set of keywords that must appear in a correct answer
 * @param questionIndexForVariant the index of an existing question to add a new variant to (if this
 *     is null, we are adding a new question)
 */
public record CreateShortAnswerQuestionDTO(
    String text, String requiredKeywords, Integer questionIndexForVariant) {}
