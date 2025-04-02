package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record MultipleChoiceAnswer(Set<Integer> value) implements Answer<Set<Integer>> {

    public MultipleChoiceAnswer(List<Integer> value) {
        this(new HashSet<>(value));
    }

    public QuestionType getQuestionType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    public AnswerDTO getAnswerDTO() {
        return new AnswerDTO(new ArrayList<>(this.value), QuestionType.MULTIPLE_CHOICE);
    }
}
