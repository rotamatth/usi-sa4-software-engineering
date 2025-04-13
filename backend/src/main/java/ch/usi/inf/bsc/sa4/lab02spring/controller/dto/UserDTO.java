package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
/**
 * DTO representing a user.
 *
 * @param id       the unique identifier of the user
 * @param name     the full name of the user
 * @param email    the user's email address
 * @param userType the role or type of the user (e.g., STUDENT, TEACHER)
 * @param stats    the user's performance statistics
 */
public record UserDTO(String id, String name, String email, UserType userType, Statistics stats) {

  /**
   * Constructs a UserDTO from a User entity.
   *
   * @param user the User entity to convert into a DTO
   */
  public UserDTO(User user) {
    this(user.getId(), user.getName(), user.getEmail(), user.getUserType(), user.getStats());
  }
}
