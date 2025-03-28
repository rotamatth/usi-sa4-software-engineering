package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserProfileDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * A service class to support user management.
 */
@Service
public class UserService {
  private final UserRepository userRepository;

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
   * Creates a new user and persists it in the DB.
   *
   * @param createUserDTO the data to create a new user.
   * @return the newly created user.
   * @spec.requires <code>createUserDTO != null</code>
   */
  public User createUser(CreateUserDTO createUserDTO) {
    User newUser = switch (createUserDTO.UserType()) {
      case TEACHER -> new Teacher(createUserDTO.name(), createUserDTO.email(), createUserDTO.password(), createUserDTO.UserType());
      case STUDENT -> new Student(createUserDTO.name(), createUserDTO.email(), createUserDTO.password(), createUserDTO.UserType());
      default -> throw new IllegalArgumentException("Invalid user type");
    };
    return this.userRepository.save(newUser);
  }

  /**
   * Looks for a user by its id.
   *
   * @param userId
   * @return an optional which contains the user with the given id if it exists, otherwise an empty optional.
   * @spec.requires <code>userId != null</code>
   */
  public Optional<User> getById(String userId) {
    return userRepository.findById(userId);
  }

  /**
   * Changes the user's password.
   *
   * @param userId      a user id.
   * @param oldPassword the old password.
   * @param newPassword the new password.
   * @return an optional with the updated user if the password has been changed successfully. An
   * empty option if the user does not exist.
   */
  public Optional<User> changePassword(String userId, String oldPassword, String newPassword) {
    Optional<User> optUser = this.getById(userId);
    return optUser.map(user -> {
      User updatedUser = user.changePassword(oldPassword, newPassword);
      return this.userRepository.save(updatedUser);
    });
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


  public boolean existsByEmail(String email) {
    return  this.userRepository.existsByEmail(email);
  }


  public boolean existsByName(String name) {
    return this.userRepository.existsByName(name);
  }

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





    @Autowired
   private TopicRepository topicRepository;
    @Autowired
    private AttemptRepository attemptRepository;
  /**
   * Returns the user profile of a user with its statistics.
   *
   * @param user the user to get the profile of.
   * @return a DTO with the user profile and statistics.
   */
  public UserProfileDTO getUserProfileWithStats(User user) {
      String userId = user.getId();

      //get all the attempts of the user
    List<Attempt> attempts = attemptRepository.findByUseridContaining(userId);
    //get the total number of attempts
    int TotalAttempts = attempts.size();
    //compute completed topics
    List<Topic> allTopics = topicRepository.findAll();
    int completedTopics = 0;

      //TODO: fetch check if all exercises are completed

    //return  Object of UserProfileDTO
    return new UserProfileDTO(
            user.getName(),
            user.getEmail(),
            TotalAttempts,
            completedTopics);
  };
}
