package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;
/**
 * DTO for creating a new true/false question.
 *
 * @param text               the text of the question
 * @param correctAnswerValue the correct answer (true or false)
 */
public record CreateTrueFalseQuestionDTO(String text, boolean correctAnswerValue) {}
