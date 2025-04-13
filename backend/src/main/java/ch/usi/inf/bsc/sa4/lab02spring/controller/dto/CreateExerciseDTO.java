package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;
/**
 * DTO for creating a new exercise.
 *
 * @param title       the title of the exercise
 * @param description a brief description of the exercise
 */
public record CreateExerciseDTO(String title, String description) {}
