package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public record ShortAnswer(Set<String> value, String originalText) implements Answer<Set<String>> {
    public ShortAnswer(String originalText) {
        // sets the value of the answer to the set of unique words found in the original text submitted by user
        this(
                new HashSet<>(
                        Arrays.asList(originalText.split("\\s+"))
                ),
                originalText
        );
    }

    public QuestionType getQuestionType() {
        return QuestionType.SHORT_ANSWER;
    }

    public AnswerDTO getAnswerDTO() {
        return new AnswerDTO(originalText, QuestionType.SHORT_ANSWER);
    }
}
