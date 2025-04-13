package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static ch.usi.inf.bsc.sa4.lab02spring.utils.UserType.STUDENT;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ChangePasswordDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import ch.usi.inf.bsc.sa4.lab02spring.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing users.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/users")
@Tag(
    name = "User Controller",
    description = "Everything that has to do with getting, creating and changing users")
public class UserController {

  private UserService userService;
  private StatisticService statisticService;

  @Autowired
  public UserController(UserService userService, StatisticService statisticService) {
    this.userService = userService;
    this.statisticService = statisticService;
  }
  /**
   * Updates and returns the statistics for the specified user.
   *
   * @param userId the ID of the user
   * @return updated UserDTO with statistics, or null if user not found
   */
  @GetMapping("/{userId}/stats")
  @Operation(
          summary = "Update and return user statistics",
          description = "Updates statistics for the given user ID and returns the updated user info."
  )
  public UserDTO getUpdatedStatistics(@PathVariable String userId) {
    var user = this.statisticService.updateStatistics(userId);
    if (user != null) {
      return new UserDTO(user);
    } else {
      return null;
    }
  }

  /**
   * Retrieves the current user's information using OAuth2 authentication.
   * Creates a new user if they don't already exist.
   *
   * @param token the OAuth2 token containing user identity info
   * @return a list with one UserDTO — existing or newly created
   */
  @GetMapping("/login")
  @Operation(
          summary = "Get current user via OAuth2 login",
          description = "Retrieves or creates the current user based on OAuth2 authentication."
  )
  public List<UserDTO> getMe(OAuth2AuthenticationToken token) {
    String userName = token.getPrincipal().getAttribute("given_name");
    String userEmail =
        token
            .getPrincipal()
            .getAttribute("preferred_username"); // This is how switch saves your email
    assert (userEmail != null && userName != null);
    if (this.userService.existsByEmail(userEmail) && this.userService.existsByName(userName)) {
      return this.userService.getByEmail(userEmail).stream().map(UserDTO::new).toList();
    } else {
      CreateUserDTO createUserDTO =
          new CreateUserDTO(
              userName, userEmail, "password", STUDENT, new Statistics(0, 0, 0, 0, 0.0));
      return List.of(new UserDTO(this.userService.createUser(createUserDTO)));
    }
  }

  //  /**
  //   * Retrieves the profile of the current user with statistics based on the OAuth2
  // authentication token.
  //   *
  //   * @param token the OAuth2 authentication token containing user information.
  //   * @return a ResponseEntity containing the UserProfileDTO if the user exists, otherwise a 404
  // NOT FOUND response.
  //   *
  //   */
  //  @GetMapping("/me/profile")
  //  @Operation(
  //          summary = "Gets the current user's profile",
  //          description = "Retrieves the profile of the current user with statistics based on the
  // OAuth2 authentication token."
  //  )
  //  public ResponseEntity<UserProfileDTO> getProfile(OAuth2AuthenticationToken token) {
  //    String userEmail = token.getPrincipal().getAttribute("preferred_username");
  //
  //    return userService.getByEmail(userEmail)
  //            .map(userService::getUserProfileWithStats) // get the user profile with stats
  //            .map(ResponseEntity::ok)
  //            .orElse(ResponseEntity.notFound().build());
  //  }


  /**
   * Retrieves the statistics for the currently authenticated user.
   *
   * @param token the OAuth2 token with user info
   * @return user's Statistics object, or 404 if not found
   */
  @GetMapping("/stats")
  @Operation(
          summary = "Get current user statistics",
          description = "Retrieves statistics for the authenticated user via OAuth2 token."
  )
  public ResponseEntity<Statistics> getUserStats(OAuth2AuthenticationToken token) {
    String userEmail = token.getPrincipal().getAttribute("preferred_username");
    return ResponseEntity.of(userService.getUserStats(userEmail));
  }

  /**
   * Retrieves all users in the system.
   *
   * @return list of all users as UserDTOs
   */
  @GetMapping("/all")
  @Operation(
          summary = "Get all users",
          description = "Returns a list of all users in the system."
  )
  public List<UserDTO> getUsers() {
    var users = this.userService.getAllUsers();
    return users.stream().map(UserDTO::new).toList();
  }

  /**
   * Creates a new user.
   *
   * @param createUserDTO the user creation request body
   * @return the newly created UserDTO
   */
  @PostMapping
  @Operation(
          summary = "Create new user",
          description = "Creates a new user."
  )
  public UserDTO createUser(@RequestBody CreateUserDTO createUserDTO) {
    return new UserDTO(userService.createUser(createUserDTO));
  }


  /**
   * Retrieves a user by their ID.
   *
   * @param id the ID of the user
   * @return UserDTO if found, 404 otherwise
   */
  @GetMapping("/{id}")
  @Operation(
          summary = "Get user by ID",
          description = "Returns user info for the given ID."
  )
  public ResponseEntity<UserDTO> getUser(@PathVariable String id) {
    return ResponseEntity.of(this.userService.getById(id).map(UserDTO::new));
  }

  /**
   * Changes the password of a user.
   *
   * @param changePasswordDTO the post request for the password change
   * @return if the password change has been successful, a 200 OK with the user dto. If the user
   *     does not exist, it returns a bad request.
   * @throws IllegalArgumentException an unhandled exception, resulting in 500 internal server
   *     error, if the password change fails.
   * @spec.requires nothing
   * @spec.modifies the persisted user.
   */
  @PostMapping("/changePassword")
  @Operation(
          summary = "Change user password",
          description = "Changes the password for the user if credentials are valid."
  )
  public ResponseEntity<UserDTO> changePassword(@RequestBody ChangePasswordDTO changePasswordDTO) {
    return ResponseEntity.of(
        this.userService
            .changePassword(
                changePasswordDTO.id(),
                changePasswordDTO.oldPassword(),
                changePasswordDTO.newPassword())
            .map(UserDTO::new));
  }

  /**
   * Searches for a user's name in the system
   *
   * @param partialName a request param with the string to search in the user's name.
   * @return a 200 OK with the list of user dtos matching the query.
   */
  @GetMapping("/search")
  @Operation(
          summary = "Search users by name",
          description = "Searches for users whose names contain the given query string."
  )
  public List<UserDTO> searchUsers(@RequestParam("query") String partialName) {
    return userService.searchUsers(partialName).stream().map(UserDTO::new).toList();
  }
}
