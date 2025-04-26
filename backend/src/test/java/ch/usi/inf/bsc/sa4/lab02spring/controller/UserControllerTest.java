package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.service.UserService;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Tests for UserController")
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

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

            assertEquals(404, responseEntity.getStatusCodeValue());
            assertNull(responseEntity.getBody());
            verify(userService, times(1)).getById("missing-id");
        }

        @Test
        @DisplayName("should return list of all users")
        void shouldReturnAllUsers() {
            User user1 = createTestUser();
            User user2 = new User("user-2", "Jane Doe", "jane@example.com", "password", UserType.STUDENT, new Statistics(0,0,0,0,0));
            when(userService.getAllUsers()).thenReturn(Arrays.asList(user1, user2));

            List<UserDTO> users = userController.getUsers();

            assertEquals(2, users.size());
            verify(userService, times(1)).getAllUsers();
        }

        @Test
        @DisplayName("should return empty list if no users")
        void shouldReturnEmptyUserList() {
            when(userService.getAllUsers()).thenReturn(Arrays.asList());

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
            CreateUserDTO createUserDTO = new CreateUserDTO("John", "john@example.com", "securePass", UserType.STUDENT, new Statistics(0,0,0,0,0));
            User createdUser = new User(
                    "new-user-id",
                    createUserDTO.name(),
                    createUserDTO.email(),
                    createUserDTO.password(),
                    createUserDTO.userType(),
                    createUserDTO.stats()
            );

            when(userService.createUser(createUserDTO)).thenReturn(createdUser);

            ResponseEntity<UserDTO> responseEntity = userController.createUser(createUserDTO);
            UserDTO response = responseEntity.getBody();

            assertNotNull(response);
            assertEquals(createdUser.getName(), response.name());
            assertEquals(201, responseEntity.getStatusCodeValue());
            verify(userService, times(1)).createUser(createUserDTO);
        }
    }

    private User createTestUser() {
        return new User("user-1", "John Doe", "john@example.com", "securePassword", UserType.TEACHER, new Statistics(0,0,0,0,0));
    }
}