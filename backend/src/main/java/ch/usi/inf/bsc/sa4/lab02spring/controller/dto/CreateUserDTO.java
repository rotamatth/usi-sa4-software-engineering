package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

/**
 * DTO for creating a new user.
 *
 * @param name     the full name of the user
 * @param email    the user's email address (used for login and communication)
 * @param password the user's raw password (to be hashed before storage)
 * @param UserType the type of user (e.g., STUDENT, TEACHER)
 * @param stats    initial statistics associated with the user
 */
public record CreateUserDTO(
    String name, String email, String password, UserType UserType, Statistics stats) {}
