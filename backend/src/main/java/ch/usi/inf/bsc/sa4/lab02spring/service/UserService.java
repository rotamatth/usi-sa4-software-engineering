package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** A service class to support user management. */
@Service
public class UserService {
  /** Repository for managing user data persistence operations. */
  private final UserRepository userRepository;

  /**
   * Constructs a new UserService with the specified user repository.
   *
   * @param userRepository the repository for managing user data persistence operations
   */
  @Autowired
  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  /**
   * Returns all existing users.
   *
   * @return a list of all existing users.
   */
  public List<User> getAllUsers() {
    return this.userRepository.findAll();
  }

  /**
   * Retrieves a user by their name.
   *
   * @param name the name of the user to find
   * @return an Optional containing the user if found, otherwise an empty Optional
   */
  public Optional<User> getByName(String name) {
    return this.userRepository.findByName(name);
  }

  /**
   * Creates a new user and persists it in the DB.
   *
   * @param createUserDTO the data to create a new user.
   * @return the newly created user.
   * @spec.requires <code>createUserDTO != null</code>
   */
  public User createUser(CreateUserDTO createUserDTO) {
    final User newUser =
        new User(
            createUserDTO.name(),
            createUserDTO.email(),
            createUserDTO.password(),
            createUserDTO.userType(),
            new Statistics(0, 0, 0, 0, 0.0));
    return this.userRepository.save(newUser);
  }

  /**
   * Looks for a user by its id.
   *
   * @param userId the ID of the user to find
   * @return an optional which contains the user with the given id if it exists, otherwise an empty
   *     optional.
   * @spec.requires <code>userId != null</code>
   */
  public Optional<User> getById(String userId) {
    return userRepository.findById(userId);
  }

  /**
   * Searches for users whose name contains a given string.
   *
   * @param partialName a partial name to search
   * @return the list of users whose name contains <code>partialName</code>.
   * @spec.requires <code>partialName != null</code>
   */
  public List<User> searchUsers(String partialName) {
    return userRepository.findByNameContaining(partialName);
  }

  /**
   * Checks if a user with the specified email exists.
   *
   * @param email the email address to check
   * @return true if a user with the given email exists, false otherwise
   * @spec.requires email != null
   */
  public boolean existsByEmail(String email) {
    return this.userRepository.existsByEmail(email);
  }

  /**
   * Checks if a user with the specified name exists.
   *
   * @param name the name to check
   * @return true if a user with the given name exists, false otherwise
   * @spec.requires name != null
   */
  public boolean existsByName(String name) {
    return this.userRepository.existsByName(name);
  }

  /**
   * Retrieves a user by their email address.
   *
   * @param email the email address of the user to find
   * @return an Optional containing the user if found, otherwise an empty Optional
   * @spec.requires email != null
   */
  public Optional<User> getByEmail(String email) {
    return this.userRepository.findByEmail(email);
  }

  /**
   * Deletes a user by its id.
   *
   * @param userId the id of the user to delete.
   * @return true if the user has been deleted, false otherwise.
   */
  public boolean deleteUserById(String userId) {
    if (userRepository.existsById(userId)) {
      userRepository.deleteById(userId);
      return true;
    } else {
      return false;
    }
  }

  /**
   * Retrieves the statistics for a user by their email address.
   *
   * @param userEmail the email address of the user whose statistics to retrieve
   * @return an Optional containing the user's statistics if the user is found, otherwise an empty
   *     Optional
   * @spec.requires userEmail != null
   */
  public Optional<Statistics> getUserStats(String userEmail) {
    return userRepository.findByEmail(userEmail).map(User::getStats);
  }
}
