package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AIAttemptResponseTest {

  private static final String TEST_ID = "test-id";
  private static final String TEST_RESPONSE = "This is a test response";
  private static final String TEST_ATTEMPT_ID = "attempt-123";
  private static final int TEST_INDEX = 1;
  private static final Rating TEST_RATING;
  private static final Boolean TEST_PUBLISHED = true;
  private static final Set<String> TEST_VOTER_IDS = Set.of("user1", "user2");

  static {
    TEST_RATING = new Rating();
    TEST_RATING.addLike();
    TEST_RATING.addLike();
    TEST_RATING.addLike();
    TEST_RATING.addLike();
    TEST_RATING.addLike();
    TEST_RATING.addDislike();
    TEST_RATING.addDislike();
  }

  private AIAttemptResponse responseWithAllParams;
  private AIAttemptResponse responseWithMinParams;

  @BeforeEach
  void setUp() {
    responseWithAllParams =
        new AIAttemptResponse(
            TEST_ID,
            TEST_RESPONSE,
            TEST_RATING,
            TEST_PUBLISHED,
            TEST_VOTER_IDS,
            TEST_ATTEMPT_ID,
            TEST_INDEX);

    responseWithMinParams = new AIAttemptResponse(TEST_RESPONSE, TEST_ATTEMPT_ID, TEST_INDEX);
  }

  @Test
  void testConstructorWithAllParameters() {
    assertEquals(TEST_ID, responseWithAllParams.getId());
    assertEquals(TEST_RESPONSE, responseWithAllParams.getResponse());
    assertEquals(TEST_RATING, responseWithAllParams.getRating());
    assertEquals(TEST_PUBLISHED, responseWithAllParams.isPublished());
    assertEquals(TEST_ATTEMPT_ID, responseWithAllParams.getAttemptId());
    assertEquals(TEST_INDEX, responseWithAllParams.getIndex());
    assertEquals(TEST_VOTER_IDS, responseWithAllParams.getVoterIds());
  }

  @Test
  void testConstructorWithMinParameters() {
    assertEquals(TEST_RESPONSE, responseWithMinParams.getResponse());
    assertEquals(TEST_ATTEMPT_ID, responseWithMinParams.getAttemptId());
    assertEquals(TEST_INDEX, responseWithMinParams.getIndex());
    assertFalse(responseWithMinParams.isPublished());
    assertEquals(0, responseWithMinParams.getRating().getLikes());
    assertEquals(0, responseWithMinParams.getRating().getDislikes());
  }

  @Test
  void testGetAttemptId() {
    assertEquals(TEST_ATTEMPT_ID, responseWithAllParams.getAttemptId());
    assertEquals(TEST_ATTEMPT_ID, responseWithMinParams.getAttemptId());
  }

  @Test
  void testGetIndex() {
    assertEquals(TEST_INDEX, responseWithAllParams.getIndex());
    assertEquals(TEST_INDEX, responseWithMinParams.getIndex());
  }

  @Test
  void testInheritedMethods() {
    assertEquals(TEST_RESPONSE, responseWithAllParams.getResponse());
    assertEquals(TEST_RATING, responseWithAllParams.getRating());
    assertEquals(TEST_PUBLISHED, responseWithAllParams.isPublished());
  }
}
