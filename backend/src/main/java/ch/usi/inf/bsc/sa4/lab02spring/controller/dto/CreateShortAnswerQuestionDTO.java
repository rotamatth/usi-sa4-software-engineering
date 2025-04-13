package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.Set;
/**
 * DTO for creating a new short-answer question.
 *
 * @param text             the question text
 * @param requiredKeywords the set of keywords that must appear in a correct answer
 */
public record CreateShortAnswerQuestionDTO(String text, Set<String> requiredKeywords) {}
