package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO for creating a new true/false question.
 *
 * @param text the text of the question
 * @param correctAnswerValue the correct answer (true or false)
 * @param questionIndexForVariant the index of an existing question to add a new variant to (if this
 *     is null, we are adding a new question, not a variant)
 */
public record CreateTrueFalseQuestionDTO(
    String text, boolean correctAnswerValue, Integer questionIndexForVariant) {}
