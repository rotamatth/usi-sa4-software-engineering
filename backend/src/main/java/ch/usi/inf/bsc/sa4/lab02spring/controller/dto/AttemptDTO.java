package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;

import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/**
 * DTO representing an attempt made by a user to solve an exercise.
 */
public record AttemptDTO(
        String attemptid,
        String userid,
        String exerciseid,
        List<AnswerDTO> answers,
        boolean successful,
        String feedback,
        List<Boolean> checkedAnswers,
        List<AIResponseDTO> aiResponses
) {
    public AttemptDTO(Attempt attempt) {
        this(
                attempt.getId(),
                attempt.getUserid(),
                attempt.getExerciseid(),
                toAnswerDTOs(attempt),
                attempt.isSuccessful(),
                attempt.getFeedback(),
                attempt.getCheckedAnswers(),
                toAIResponseDTOs(attempt)
        );
    }

    private static List<AnswerDTO> toAnswerDTOs(Attempt a) {
        if (a.getAnswers() == null) return List.of();
        return IntStream.range(0, a.getAnswers().size())
                .mapToObj(i -> new AnswerDTO(i, a.getAnswers().get(i)))
                .toList();
    }

    private static List<AIResponseDTO> toAIResponseDTOs(Attempt a) {
        if (a.getAiResponses() == null) return Collections.emptyList();
        return a.getAiResponses().stream()
                .map(AIResponseDTO::new)
                .toList();
    }
}