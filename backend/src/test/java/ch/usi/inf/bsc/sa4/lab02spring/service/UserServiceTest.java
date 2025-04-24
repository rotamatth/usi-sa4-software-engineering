package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.model.WrongPasswordException;
import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("The User service")
class UserServiceTest {

    @Autowired
    private UserService userService;

    private CreateUserDTO dto;
    private User createdUser;

    @BeforeEach
    void init() {
        dto = new CreateUserDTO(
                "Alan Turing",
                "alan.turing@history.test",
                "turing-password",
                UserType.STUDENT,
                new Statistics(0, 0, 0, 0, 0)
        );
        createdUser = userService.createUser(dto);
    }

    @AfterEach
    void cleanup() {
        userService.deleteUserById(createdUser.getId());
    }

    @Test
    @DisplayName("creates users with the requested attributes")
    void createUserPopulatesFields() {
        assertAll(
                () -> assertNotNull(createdUser.getId()),
                () -> assertEquals(dto.name(), createdUser.getName()),
                () -> assertEquals(dto.email(), createdUser.getEmail()),
                () -> assertEquals(dto.UserType(), createdUser.getUserType()),
                () -> assertEquals(dto.stats(), createdUser.getStats()),
                () -> assertNotEquals(dto.password(), createdUser.getPasswordHash()),
                () -> assertTrue(PasswordHashingUtils.passwordMatches(
                        dto.password(), createdUser.getPasswordHash()
                ))
        );
    }

    @Test
    @DisplayName("retrieves a user by its id")
    void getByIdReturnsUser() {
        Optional<User> retrieved = userService.getById(createdUser.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(createdUser.getId(), retrieved.get().getId());
    }

    @Test
    @DisplayName("returns all users")
    void getAllUsersContainsTheNewUser() {
        List<User> users = userService.getAllUsers();
        assertTrue(users.stream()
                .anyMatch(u -> u.getId().equals(createdUser.getId()))
        );
    }

    @Test
    @DisplayName("changes a user password through the service layer")
    void changePasswordWorks() {
        Optional<User> updatedOpt = userService.changePassword(
                createdUser.getId(), "turing-password", "new-pw"
        );
        assertTrue(updatedOpt.isPresent());
        User updated = updatedOpt.get();
        assertTrue(PasswordHashingUtils.passwordMatches(
                "new-pw", updated.getPasswordHash()
        ));

        // original password must now be invalid
        assertThrows(WrongPasswordException.class, () ->
                userService.changePassword(
                        createdUser.getId(), "turing-password", "whatever"
                )
        );
    }

    @Test
    @DisplayName("returns empty Optional when changing password of a non-existent user")
    void changePasswordUserNotFound() {
        assertTrue(
                userService.changePassword("does-not-exist", "x", "y").isEmpty()
        );
    }

    @Test
    @DisplayName("searches users by name (case-sensitive)")
    void searchByNameWorks() {
        List<User> result = userService.searchUsers("Turing");
        assertTrue(result.stream()
                .anyMatch(u -> u.getId().equals(createdUser.getId()))
        );
    }

    @Test
    @DisplayName("returns empty when partial name has no match")
    void searchByNameNoMatch() {
        List<User> result = userService.searchUsers("NoSuchName");
        assertTrue(result.isEmpty());
    }

    @Nested
    @DisplayName("when deleting a user")
    class Deletion {

        @Test
        @DisplayName("deletes existing user and returns true")
        void deleteExistingUser() {
            assertTrue(userService.deleteUserById(createdUser.getId()));
            assertFalse(userService.getById(createdUser.getId()).isPresent());
        }

        @Test
        @DisplayName("returns false for unknown ids")
        void deleteUnknownUser() {
            assertFalse(userService.deleteUserById("non-existent-id"));
        }
    }
}