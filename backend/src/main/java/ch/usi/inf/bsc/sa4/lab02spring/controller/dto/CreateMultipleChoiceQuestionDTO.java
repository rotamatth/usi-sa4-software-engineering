package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.List;
import java.util.Set;

public record CreateMultipleChoiceQuestionDTO(
    String text, List<String> options, Set<Integer> correctOptions) {}
