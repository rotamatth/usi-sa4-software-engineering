package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.List;

/**
 * DTO used for creating a new attempt submission.
 *
 * @param userid the ID of the user making the attempt
 * @param exerciseid the ID of the exercise being attempted
 * @param answers the list of answers submitted by the user
 * @param variantsAnswered the indices of variants that have been answered
 */
public record CreateAttemptDTO(
    String userid, String exerciseid, List<AnswerDTO> answers, List<Integer> variantsAnswered) {}
