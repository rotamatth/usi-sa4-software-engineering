package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Tests for User entity")
class UserTest {

  @Test
  @DisplayName("sanity: class-level placeholder test for Sonar S2187")
  void userTestPresence() {
    // no-op placeholder so Sonar sees at least one direct @Test in this file
  }

  @Nested
  @DisplayName("User Creation")
  class CreationTests {

    @Test
    @DisplayName("should create a user with all valid fields")
    void shouldCreateUserSuccessfully() {
      Statistics stats = new Statistics(10, 5, 3, 7, 80.0);
      User user =
          new User("user-1", "John Doe", "john@example.com", "securePass", UserType.STUDENT, stats);

      assertNotNull(user);
      assertEquals("user-1", user.getId());
      assertEquals("John Doe", user.getName());
      assertEquals("john@example.com", user.getEmail());
      assertEquals("securePass", user.getPasswordHash());
      assertEquals(UserType.STUDENT, user.getUserType());
      assertEquals(stats, user.getStats());
    }

    @Test
    @DisplayName("should create a user with empty Statistics")
    void shouldCreateUserWithEmptyStats() {
      Statistics stats = new Statistics(0, 0, 0, 0, 0.0);
      User user =
          new User(
              "user-2", "Jane Smith", "jane@example.com", "anotherPass", UserType.TEACHER, stats);

      assertNotNull(user.getStats());
      assertEquals(0, user.getStats().total());
      assertEquals(0, user.getStats().correct());
      assertEquals(0, user.getStats().incorrect());
      assertEquals(0, user.getStats().totalExercisesAssigned());
      assertEquals(0.0, user.getStats().completionRate());
    }
  }

  @Nested
  @DisplayName("Edge Cases")
  class EdgeCaseTests {

    @Test
    @DisplayName("should allow null statistics")
    void shouldAllowNullStatistics() {
      User user =
          new User("user-3", "Tom Null", "tom@example.com", "pass123", UserType.STUDENT, null);

      assertNotNull(user);
      assertNull(user.getStats());
    }

    @Test
    @DisplayName("should allow blank email and name")
    void shouldAllowBlankFields() {
      Statistics stats = new Statistics(1, 1, 0, 0, 100.0);
      User user = new User("user-4", "", "", "blankPass", UserType.TEACHER, stats);

      assertEquals("", user.getName());
      assertEquals("", user.getEmail());
      assertEquals("blankPass", user.getPasswordHash());
    }

    @Test
    @DisplayName("should allow null password")
    void shouldAllowNullPassword() {
      Statistics stats = new Statistics(1, 1, 0, 0, 100.0);
      User user =
          new User(
              "user-5", "Null Password", "nullpass@example.com", null, UserType.STUDENT, stats);

      assertNull(user.getPasswordHash());
    }
  }

  @Nested
  @DisplayName("User Type Tests")
  class UserTypeTests {

    @Test
    @DisplayName("should correctly assign user type TEACHER")
    void shouldAssignUserTypeTeacher() {
      Statistics stats = new Statistics(2, 2, 0, 0, 100.0);
      User user =
          new User(
              "user-6", "Teacher Joe", "teacher@example.com", "teachPass", UserType.TEACHER, stats);

      assertEquals(UserType.TEACHER, user.getUserType());
    }

    @Test
    @DisplayName("should correctly assign user type STUDENT")
    void shouldAssignUserTypeStudent() {
      Statistics stats = new Statistics(2, 1, 1, 0, 50.0);
      User user =
          new User(
              "user-7",
              "Student Jane",
              "student@example.com",
              "studentPass",
              UserType.STUDENT,
              stats);

      assertEquals(UserType.STUDENT, user.getUserType());
    }
  }
}
