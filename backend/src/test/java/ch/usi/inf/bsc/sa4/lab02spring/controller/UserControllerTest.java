package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import ch.usi.inf.bsc.sa4.lab02spring.service.UserService;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

@DisplayName("Tests for UserController")
class UserControllerTest {

  @Mock private UserService userService;
  @Mock private StatisticService statisticService;
  @InjectMocks private UserController userController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Nested
  @DisplayName("Fetching Users")
  class FetchingUsers {

    @Test
    @DisplayName("should return a user by ID if found")
    void shouldReturnUserById() {
      User user = createTestUser();
      when(userService.getById("user-1")).thenReturn(Optional.of(user));

      ResponseEntity<UserDTO> responseEntity = userController.getUser("user-1");
      UserDTO response = responseEntity.getBody();

      assertNotNull(response);
      assertEquals(user.getId(), response.id());
      verify(userService, times(1)).getById("user-1");
    }

    @Test
    @DisplayName("should return 404 if user not found by ID")
    void shouldReturn404IfUserNotFound() {
      when(userService.getById("missing-id")).thenReturn(Optional.empty());

      ResponseEntity<UserDTO> responseEntity = userController.getUser("missing-id");

      assertEquals(404, responseEntity.getStatusCode().value());
      assertNull(responseEntity.getBody());
      verify(userService, times(1)).getById("missing-id");
    }

    @Test
    @DisplayName("should return list of all users")
    void shouldReturnAllUsers() {
      User user1 = createTestUser();
      User user2 =
          new User(
              "user-2",
              "Jane Doe",
              "jane@example.com",
              "password",
              UserType.STUDENT,
              new Statistics(0, 0, 0, 0, 0));
      when(userService.getAllUsers()).thenReturn(Arrays.asList(user1, user2));

      List<UserDTO> users = userController.getUsers();

      assertEquals(2, users.size());
      verify(userService, times(1)).getAllUsers();
    }

    @Test
    @DisplayName("should return empty list if no users")
    void shouldReturnEmptyUserList() {
      when(userService.getAllUsers()).thenReturn(List.of());

      List<UserDTO> users = userController.getUsers();

      assertTrue(users.isEmpty());
      verify(userService, times(1)).getAllUsers();
    }
  }

  @Nested
  @DisplayName("Creating Users")
  class CreatingUsers {

    @Test
    @DisplayName("should create a new user successfully")
    void shouldCreateNewUser() {
      CreateUserDTO createUserDTO =
          new CreateUserDTO(
              "John",
              "john@example.com",
              "securePass",
              UserType.STUDENT,
              new Statistics(0, 0, 0, 0, 0));
      User createdUser =
          new User(
              "new-user-id",
              createUserDTO.name(),
              createUserDTO.email(),
              createUserDTO.password(),
              createUserDTO.userType(),
              createUserDTO.stats());

      when(userService.createUser(createUserDTO)).thenReturn(createdUser);

      UserDTO responseEntity = userController.createUser(createUserDTO);
      assertEquals(createdUser.getName(), responseEntity.name());
      verify(userService, times(1)).createUser(createUserDTO);
    }
  }

  private User createTestUser() {
    return new User(
        "user-1",
        "John Doe",
        "john@example.com",
        "securePassword",
        UserType.TEACHER,
        new Statistics(0, 0, 0, 0, 0));
  }

  @Test
  @DisplayName("should return updated statistics when user is found")
  void shouldReturnUpdatedStatistics_whenUserExists() {
    User user = createTestUser();
    when(statisticService.updateStatistics("user-1")).thenReturn(user); // FIXED LINE

    UserDTO result = userController.getUpdatedStatistics("user-1");

    assertNotNull(result);
    assertEquals("user-1", result.id());
    verify(statisticService, times(1)).updateStatistics("user-1"); // FIXED LINE
  }

  @Test
  @DisplayName("should return null when updated statistics returns null")
  void shouldReturnNull_whenStatisticsUserNotFound() {
    when(statisticService.updateStatistics("unknown")).thenReturn(null);

    UserDTO result = userController.getUpdatedStatistics("unknown");

    assertNull(result);
    verify(statisticService).updateStatistics("unknown");
  }

  @Test
  @DisplayName("should return list of users from getMe if user exists")
  void shouldReturnUserListFromGetMe_whenUserExists() {
    var token =
        mock(
            org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
                .class);
    var principal = mock(org.springframework.security.oauth2.core.user.OAuth2User.class);

    when(token.getPrincipal()).thenReturn(principal);
    when(principal.getAttribute("given_name")).thenReturn("John Doe");
    when(principal.getAttribute("preferred_username")).thenReturn("john@example.com");
    when(userService.existsByEmail("john@example.com")).thenReturn(true);
    when(userService.existsByName("John Doe")).thenReturn(true);

    User user = createTestUser();
    when(userService.getByEmail("john@example.com")).thenReturn(Optional.of(user));

    List<UserDTO> result = userController.getMe(token);

    assertEquals(1, result.size());
    assertEquals("user-1", result.getFirst().id());
  }

  @Test
  @DisplayName("should create new user in getMe if user doesn't exist")
  void shouldCreateNewUserInGetMe_whenUserDoesNotExist() {
    var token =
        mock(
            org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
                .class);
    var principal = mock(org.springframework.security.oauth2.core.user.OAuth2User.class);

    when(token.getPrincipal()).thenReturn(principal);
    when(principal.getAttribute("given_name")).thenReturn("Jane Doe");
    when(principal.getAttribute("preferred_username")).thenReturn("jane@example.com");

    when(userService.existsByEmail("jane@example.com")).thenReturn(false);
    when(userService.existsByName("Jane Doe")).thenReturn(false);

    User user =
        new User(
            "user-2",
            "Jane Doe",
            "jane@example.com",
            "password",
            UserType.STUDENT,
            new Statistics(0, 0, 0, 0, 0));
    when(userService.createUser(any(CreateUserDTO.class))).thenReturn(user);

    List<UserDTO> result = userController.getMe(token);

    assertEquals(1, result.size());
    assertEquals("Jane Doe", result.getFirst().name());
  }

  @Test
  @DisplayName("should return user statistics from getUserStats")
  void shouldReturnUserStatistics() {
    var token =
        mock(
            org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
                .class);
    var principal = mock(org.springframework.security.oauth2.core.user.OAuth2User.class);
    Statistics stats = new Statistics(1, 2, 3, 4, 5.0);

    when(token.getPrincipal()).thenReturn(principal);
    when(principal.getAttribute("preferred_username")).thenReturn("john@example.com");
    when(userService.getUserStats("john@example.com")).thenReturn(Optional.of(stats));

    ResponseEntity<Statistics> response = userController.getUserStats(token);

    assertEquals(200, response.getStatusCode().value());
    assertEquals(stats, response.getBody());
  }

  @Test
  @DisplayName("should return list of users from search")
  void shouldReturnUserListFromSearch() {
    User user = createTestUser();
    when(userService.searchUsers("john")).thenReturn(List.of(user));

    List<UserDTO> result = userController.searchUsers("john");

    assertEquals(1, result.size());
    assertEquals("user-1", result.getFirst().id());
  }
}
