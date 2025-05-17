package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AIAttemptResponseTest {

  private static final String TEST_ID = "test-id";
  private static final String TEST_RESPONSE = "This is a test response";
  private static final String TEST_ATTEMPT_ID = "attempt-123";
  private static final int TEST_INDEX = 1;
  private static final Boolean TEST_PUBLISHED = true;
  private static final List<String> TEST_COMMENTS = List.of("Comment 1", "Comment 2");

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
            new ArrayList<>(TEST_COMMENTS));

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
    assertEquals(TEST_COMMENTS, responseWithAllParams.getComments());
  }

  @Test
  void testConstructorWithMinParameters() {
    assertEquals(TEST_RESPONSE, responseWithMinParams.getResponse());
    assertEquals(TEST_ATTEMPT_ID, responseWithMinParams.getAttemptId());
    assertEquals(TEST_INDEX, responseWithMinParams.getIndex());
    assertTrue(responseWithMinParams.getComments().isEmpty());
  }

  @Test
  void testAddComment() {
    String newComment = "New Comment";
    responseWithAllParams.addComment(newComment);
    assertTrue(responseWithAllParams.getComments().contains(newComment));
    assertEquals(3, responseWithAllParams.getComments().size());
  }

  @Test
  void testUpdateComment() {
    final String updatedComment = "Updated Comment";
    final List<String> comments = responseWithAllParams.getComments();
    comments.set(0, updatedComment);
    responseWithAllParams.setComments(comments);
    assertEquals(updatedComment, responseWithAllParams.getComments().getFirst());
  }

  @Test
  void testSetComments() {
    List<String> newComments = List.of("New Comment 1", "New Comment 2");
    responseWithAllParams.setComments(newComments);
    assertEquals(newComments, responseWithAllParams.getComments());
  }

  @Test
  void testSetCommentsToNull() {
    responseWithAllParams.setComments(null);
    assertTrue(responseWithAllParams.getComments().isEmpty());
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
