package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO for submitting feedback related to an attempt or exercise.
 *
 * @param feedback the feedback message provided to the user
 */
public record CreateFeedbackDTO(String feedback) {}
