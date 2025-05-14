package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AIAttemptResponseTest {

  private static final String TEST_ID = "test-id";
  private static final String TEST_RESPONSE = "This is a test response";
  private static final String TEST_ATTEMPT_ID = "attempt-123";
  private static final int TEST_INDEX = 1;
  private static final Boolean TEST_PUBLISHED = true;
  private static final String TEST_COMMENT = "This is a test comment";

  private static Rating createTestRating() {
    Rating rating = new Rating();
    rating.addLike("user1");
    rating.addLike("user2");
    rating.addDislike("user3");
    return rating;
  }

  private AIAttemptResponse responseWithAllParams;
  private AIAttemptResponse responseWithMinParams;

  @BeforeEach
  void setUp() {
    responseWithAllParams =
        new AIAttemptResponse(
            TEST_ID,
            TEST_RESPONSE,
            createTestRating(),
            TEST_PUBLISHED,
            TEST_ATTEMPT_ID,
            TEST_INDEX,
            TEST_COMMENT);

    responseWithMinParams = new AIAttemptResponse(TEST_RESPONSE, TEST_ATTEMPT_ID, TEST_INDEX);
  }

  @Test
  void testConstructorWithAllParameters() {
    assertEquals(TEST_ID, responseWithAllParams.getId());
    assertEquals(TEST_RESPONSE, responseWithAllParams.getResponse());
    assertEquals(2, responseWithAllParams.getRating().getLikes());
    assertEquals(1, responseWithAllParams.getRating().getDislikes());
    assertEquals(TEST_PUBLISHED, responseWithAllParams.isPublished());
    assertEquals(TEST_ATTEMPT_ID, responseWithAllParams.getAttemptId());
    assertEquals(TEST_INDEX, responseWithAllParams.getIndex());
    assertEquals(TEST_COMMENT, responseWithAllParams.getComment());
  }

  @Test
  void testConstructorWithMinParameters() {
    assertEquals(TEST_RESPONSE, responseWithMinParams.getResponse());
    assertEquals(TEST_ATTEMPT_ID, responseWithMinParams.getAttemptId());
    assertEquals(TEST_INDEX, responseWithMinParams.getIndex());
    assertEquals("", responseWithMinParams.getComment());
  }

  @Test
  void testSetComment() {
    String newComment = "New test comment";
    responseWithMinParams.setComment(newComment);
    assertEquals(newComment, responseWithMinParams.getComment());
  }

  @Test
  void testSetCommentToNull() {
    responseWithAllParams.setComment(null);
    assertNull(responseWithAllParams.getComment());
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
    assertEquals(2, responseWithAllParams.getRating().getLikes());
    assertEquals(1, responseWithAllParams.getRating().getDislikes());
    assertEquals(TEST_PUBLISHED, responseWithAllParams.isPublished());
  }
}
