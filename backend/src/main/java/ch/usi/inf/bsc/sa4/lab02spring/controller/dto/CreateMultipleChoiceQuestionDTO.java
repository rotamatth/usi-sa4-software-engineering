package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.List;
import java.util.Set;

/**
 * DTO for creating a new multiple-choice question.
 *
 * @param text the question text
 * @param options the list of all possible answer options
 * @param correctOptions the set of indices (0-based), indicating which options are correct
 * @param questionIndexForVariant the index of an existing question to add a new variant to (if this
 *     is null, we are adding a new question)
 */
public record CreateMultipleChoiceQuestionDTO(
    String text,
    List<String> options,
    Set<Integer> correctOptions,
    Integer questionIndexForVariant) {}
