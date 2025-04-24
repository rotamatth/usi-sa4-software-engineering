package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("The User domain object - comprehensive tests")
class UserTests {
    private static final String INITIAL_ID       = "babbage-id";
    private static final String INITIAL_PASSWORD = "REMOVED";
    private static final Statistics EMPTY_STATS  = new Statistics(0,0,0,0,0);

    /** Quickly builds a valid User instance for tests that only need a baseline object. */
    private static User sampleUser() {
        return new User(
                "Sample Name",
                "sample@test",
                INITIAL_PASSWORD,
                UserType.STUDENT,
                EMPTY_STATS
        );
    }

    @Test @DisplayName("id-based constructor keeps supplied hash and id")
    void idConstructorKeepsHashAndId() {
        String preHashed = PasswordHashingUtils.hashPassword(INITIAL_PASSWORD);
        User u = new User(
                INITIAL_ID,
                "Some Name",
                "mail@test",
                preHashed,
                UserType.STUDENT,
                EMPTY_STATS
        );
        assertAll(
                () -> assertEquals(INITIAL_ID, u.getId()),
                () -> assertEquals(preHashed, u.getPasswordHash())
        );
    }

    @Test @DisplayName("fresh constructor hashes password")
    void freshConstructorHashes() {
        User u = new User(
                "Some Name",
                "mail@test",
                INITIAL_PASSWORD,
                UserType.TEACHER,
                EMPTY_STATS
        );
        assertAll(
                () -> assertNotNull(u.getPasswordHash()),
                () -> assertNotEquals(INITIAL_PASSWORD, u.getPasswordHash()),
                () -> assertTrue(PasswordHashingUtils.passwordMatches(INITIAL_PASSWORD, u.getPasswordHash()))
        );
    }

    @Nested @DisplayName("changePassword behavior")
    class ChangePasswordTests {
        private User user;

        @BeforeEach
        void setup() {
            user = new User(
                    "Name",
                    "mail@test",
                    INITIAL_PASSWORD,
                    UserType.STUDENT,
                    EMPTY_STATS
            );
        }

        @Test @DisplayName("throws when old password is wrong")
        void wrongOldThrows() {
            assertThrows(WrongPasswordException.class,
                    () -> user.changePassword("wrong-password", "new-password")
            );
        }

        @Test @DisplayName("updates hash and returns same instance when correct")
        void correctChanges() {
            String oldHash = user.getPasswordHash();
            User returned = user.changePassword(INITIAL_PASSWORD, "new-password");
            String newHash = user.getPasswordHash();

            assertAll(
                    () -> assertSame(user, returned),
                    () -> assertNotEquals(oldHash, newHash),
                    () -> assertTrue(PasswordHashingUtils.passwordMatches("new-password", newHash))
            );
        }

        @Test @DisplayName("does not accept original password after change")
        void originalNoLongerValid() {
            user.changePassword(INITIAL_PASSWORD, "new-one");
            assertThrows(WrongPasswordException.class,
                    () -> user.changePassword(INITIAL_PASSWORD, "whatever")
            );
        }

        @Test @DisplayName("accepts newly set password for another change")
        void newWorksForNext() {
            user.changePassword(INITIAL_PASSWORD, "first-change");
            User second = user.changePassword("first-change", "second-change");
            assertTrue(PasswordHashingUtils.passwordMatches("second-change", second.getPasswordHash()));
        }
    }

    @Nested
    @DisplayName("invalid or boundary input")
    class InvalidInputTests {

        @ParameterizedTest(name = "changePassword rejects newPwd=\"{0}\"")
        @NullSource
        @EmptySource
        @ValueSource(strings = {" ", "\t", "   "})
        void changePasswordRejectsNullOrBlank(String newPwd) {
            User u = sampleUser();
            assertThrows(IllegalArgumentException.class,
                    () -> u.changePassword(INITIAL_PASSWORD, newPwd));
        }

        @Test
        @DisplayName("updateStats rejects null argument")
        void updateStatsRejectsNull() {
            User u = sampleUser();
            assertThrows(NullPointerException.class, () -> u.updateStats(null));
        }

        @Test
        @DisplayName("hashing works for a very long password (70 000 chars)")
        void veryLongPasswordHashes() {
            String longPwd = "x".repeat(70_000);
            String hash = PasswordHashingUtils.hashPassword(longPwd);
            assertTrue(PasswordHashingUtils.passwordMatches(longPwd, hash));
        }

        @Test
        @DisplayName("hashing works for exotic Unicode characters")
        void unicodePasswordHashes() {
            String unicodePwd = "Pässwörd🔒🎉漢字";
            String hash = PasswordHashingUtils.hashPassword(unicodePwd);
            assertTrue(PasswordHashingUtils.passwordMatches(unicodePwd, hash));
        }
    }

    @Test @DisplayName("statistics can be updated")
    void updateStatsReplacesStats() {
        User u = new User(
                "Name",
                "mail@test",
                INITIAL_PASSWORD,
                UserType.STUDENT,
                EMPTY_STATS
        );
        Statistics updated = new Statistics(10, 8, 2, 10, 0.8);
        u.updateStats(updated);
        assertEquals(updated, u.getStats());
    }
}