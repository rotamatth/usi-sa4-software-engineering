package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Tests for UserService")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Nested
    @DisplayName("Saving Users")
    class SavingUsers {

        @Test
        @DisplayName("should save user successfully")
        void shouldSaveUser() {
            User user = createTestUser();
            when(userRepository.save(user)).thenReturn(user);

            User saved = userService.save(user);

            assertNotNull(saved);
            assertEquals(user.getId(), saved.getId());
            verify(userRepository, times(1)).save(user);
        }
    }

    @Nested
    @DisplayName("Fetching Users")
    class FetchingUsers {

        @Test
        @DisplayName("should find user by ID")
        void shouldFindUserById() {
            User user = createTestUser();
            when(userRepository.findById("user-1")).thenReturn(Optional.of(user));

            Optional<User> result = userService.getById("user-1");

            assertTrue(result.isPresent());
            assertEquals(user.getId(), result.get().getId());
            verify(userRepository, times(1)).findById("user-1");
        }

        @Test
        @DisplayName("should return empty if user not found by ID")
        void shouldReturnEmptyIfNotFoundById() {
            when(userRepository.findById("missing-id")).thenReturn(Optional.empty());

            Optional<User> result = userService.getById("missing-id");

            assertFalse(result.isPresent());
            verify(userRepository, times(1)).findById("missing-id");
        }

        @Test
        @DisplayName("should find user by email")
        void shouldFindUserByEmail() {
            User user = createTestUser();
            when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));

            Optional<User> result = userService.getByEmail("john@example.com");

            assertTrue(result.isPresent());
            assertEquals(user.getEmail(), result.get().getEmail());
            verify(userRepository, times(1)).findByEmail("john@example.com");
        }

        @Test
        @DisplayName("should return empty if user not found by email")
        void shouldReturnEmptyIfNotFoundByEmail() {
            when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

            Optional<User> result = userService.getByEmail("missing@example.com");

            assertFalse(result.isPresent());
            verify(userRepository, times(1)).findByEmail("missing@example.com");
        }

        @Test
        @DisplayName("should find all users")
        void shouldFindAllUsers() {
            User user1 = createTestUser();
            User user2 = new User("user-2", "Jane Doe", "jane@example.com", "pass", UserType.TEACHER, new Statistics(0,0,0,0,0));
            when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

            List<User> users = userService.getAllUsers();

            assertEquals(2, users.size());
            verify(userRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Creating Users")
    class CreatingUsers {

        @Test
        @DisplayName("should create user from CreateUserDTO")
        void shouldCreateUserFromDTO() {
            CreateUserDTO dto = new CreateUserDTO("John", "john@example.com", "securePass", UserType.STUDENT, new Statistics(5, 3, 2, 0, 60.0));

            User user = userService.createUser(dto);

            assertNotNull(user);
            assertEquals(dto.name(), user.getName());
            assertEquals(dto.email(), user.getEmail());
            assertEquals(dto.password(), user.getPasswordHash());
            assertEquals(dto.userType(), user.getUserType());
            assertEquals(dto.stats(), user.getStats());
        }
    }

    private User createTestUser() {
        return new User("user-1", "John Doe", "john@example.com", "securePass", UserType.STUDENT, new Statistics(10, 5, 2, 3, 66.7));
    }
}