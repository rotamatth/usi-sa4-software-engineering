package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AIFeedbackTest {

  @Test
  void testConstructorWithId() {
    String id = "test-id";
    List<AIResponse> responses = new ArrayList<>();
    AIFeedback feedback = new AIFeedback(id, responses);

    assertEquals(id, feedback.getId());
    assertNotNull(feedback.getResponses());
    assertTrue(feedback.getResponses().isEmpty());
  }

  @Test
  void testConstructorWithoutId() {
    List<AIResponse> responses = new ArrayList<>();
    AIFeedback feedback = new AIFeedback(responses);

    assertNull(feedback.getId());
    assertNotNull(feedback.getResponses());
    assertTrue(feedback.getResponses().isEmpty());
  }

  @Test
  void testGetResponsesReturnsNewList() {
    List<AIResponse> responses = new ArrayList<>();
    AIFeedback feedback = new AIFeedback(responses);

    List<AIResponse> returnedResponses = feedback.getResponses();
    returnedResponses.add(null);

    assertTrue(feedback.getResponses().isEmpty());
  }
}
