package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a user in the system, storing credentials, user type, and statistics.
 */
@Document(collection = "users")
public class User {
  @Id private String id;
  private final String name;
  private final String email;
  private String password;
  private final UserType UserType;
  private Statistics stats;

  /**
   * Constructor used by the persistence framework to restore a user.
   *
   * @param id the unique identifier of the user
   * @param name the user's name
   * @param email the user's email
   * @param password hashed password
   * @param UserType the type of user (e.g., STUDENT, TEACHER)
   * @param stats user statistics
   */
  @PersistenceConstructor
  public User(
      String id, String name, String email, String password, UserType UserType, Statistics stats) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.password = password;
    this.UserType = UserType;
    this.stats = stats;
  }

  /**
   * Creates a new user instance with password hashing.
   *
   * @param name the user's name
   * @param email the user's email
   * @param password plain text password to be hashed
   * @param UserType the type of user
   * @param stats initial statistics
   */
  public User(String name, String email, String password, UserType UserType, Statistics stats) {
    this.name = name;
    this.email = email;
    this.password = PasswordHashingUtils.hashPassword(password);
    this.UserType = UserType;
    this.stats = stats;
  }

  /**
   * Returns the unique identifier of the user.
   *
   * @return user ID
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the email of the user.
   *
   * @return user email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Returns the name of the user.
   *
   * @return user name
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the hashed password of the user.
   *
   * @return hashed password
   */
  public String getPasswordHash() {
    return password;
  }

  /**
   * Returns the statistics associated with the user.
   *
   * @return user statistics
   */
  public Statistics getStats() {
    return this.stats;
  }

  /**
   * Attempts to change the user's password.
   *
   * @param oldPassword the current password
   * @param newPassword the new password to set
   * @return this user with updated password
   * @throws WrongPasswordException if the old password does not match
   */
  public User changePassword(String oldPassword, String newPassword) {
    boolean isMatching = PasswordHashingUtils.passwordMatches(oldPassword, this.getPasswordHash());
    if (!isMatching) {
      throw new WrongPasswordException("password doesn't match");
    }
    this.password = PasswordHashingUtils.hashPassword(newPassword);
    return this;
  }

  /**
   * Updates the statistics of the user.
   *
   * @param stats new statistics to assign
   */
  public void updateStats(Statistics stats) {
    this.stats = stats;
  }

  /**
   * Returns the user type.
   *
   * @return user type
   */
  public UserType getUserType() {
    return this.UserType;
  }
}
