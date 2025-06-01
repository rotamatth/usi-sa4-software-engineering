package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.time.LocalDateTime;

/**
 * DTO for creating a new exercise.
 *
 * @param title the title of the exercise
 * @param description a brief description of the exercise
 * @param startTime the time when the exercise becomes available (optional)
 * @param endTime the time when the exercise stops being available (optional)
 */
public record CreateExerciseDTO(
    String title, String description, LocalDateTime startTime, LocalDateTime endTime) {}
