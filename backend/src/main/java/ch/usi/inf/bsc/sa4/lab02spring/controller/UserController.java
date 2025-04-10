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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** The controller for users. */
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

  @GetMapping("/{userId}/stats")
  public UserDTO getUpdatedStatistics(@PathVariable String userId) {
    var user = this.statisticService.updateStatistics(userId);
    if (user != null) {
      return new UserDTO(user);
    } else {
      return null;
    }
  }

  /**
   * Retrieves the current user's information based on the OAuth2 authentication token.
   *
   * @param token the OAuth2 authentication token containing user information.
   * @return a list of UserDTOs representing the current user. If the user does not exist, a new
   *     user is created and returned.
   */
  @GetMapping("/login")
  @Operation(
      summary = "Get current user's information",
      description =
          "Retrieves the current user's information based on the OAuth2 authentication token.")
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

  @GetMapping("/stats")
  @Operation(
      summary = "Gets the user statistics",
      description =
          "Retrieves the profile of the user with statistics based on the provided user ID.")
  public ResponseEntity<Statistics> getUserStats(OAuth2AuthenticationToken token) {
    String userEmail = token.getPrincipal().getAttribute("preferred_username");
    return ResponseEntity.of(userService.getUserStats(userEmail));
  }

  /**
   * Returns the list of existing users.
   *
   * @return a list of existing users.
   */
  @GetMapping("/all")
  @Operation(summary = "Gets all existing users", description = "Gets all existing users.")
  public List<UserDTO> getUsers() {
    var users = this.userService.getAllUsers();
    return users.stream().map(UserDTO::new).toList();
  }

  /**
   * Adds a new user.
   *
   * @param createUserDTO the information needed to create a user.
   * @return a 200 OK with the newly created user DTO.
   * @spec.modifies the list of users in the system.
   * @spec.requires nothing
   */
  @PostMapping
  @Operation(summary = "Adds a new user", description = "Adds a new user.")
  public UserDTO createUser(@RequestBody CreateUserDTO createUserDTO) {
    return new UserDTO(userService.createUser(createUserDTO));
  }

  /**
   * Returns the user dto with the given id.
   *
   * @param id a path variable containing the user's id.
   * @return a 200 OK if the user exists, a 404 NOT FOUND otherwise.
   */
  @GetMapping("/{id}")
  @Operation(
      summary = "Returns the user dto with the given id",
      description = "Returns the user dto with the given id.")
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
      summary = "Changes the password of a user",
      description = "Changes the password of a user.")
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
      summary = "Searches for a user's name in the system",
      description = "Searches for a user's name in the system")
  public List<UserDTO> searchUsers(@RequestParam("query") String partialName) {
    return userService.searchUsers(partialName).stream().map(UserDTO::new).toList();
  }
}
