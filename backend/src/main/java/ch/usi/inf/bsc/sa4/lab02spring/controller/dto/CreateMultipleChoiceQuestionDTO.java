package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.List;

public record CreateMultipleChoiceQuestionDTO(String text, List<String> options, List<Integer> correctOptions) {
}
