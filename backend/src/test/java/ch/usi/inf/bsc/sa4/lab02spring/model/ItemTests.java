package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Item Base Class Tests")
class ItemTests {

  // Test implementation of Item for testing abstract class
  private static class TestItem extends Item {
    public TestItem(String id, String title, String description, String icon, String topicid) {
      super(id, title, description, icon, topicid);
    }

    public TestItem(String title, String description, String icon, String topicid) {
      super(title, description, icon, topicid);
    }
  }

  @Test
  @DisplayName("Should construct Item with all fields including ID")
  void testItemConstructorWithId() {
    TestItem item = new TestItem("123", "Test Item", "Test Description", "test_icon", "topic_1");

    assertEquals("123", item.getId());
    assertEquals("Test Item", item.getTitle());
    assertEquals("Test Description", item.getDescription());
    assertEquals("test_icon", item.getIcon());
    assertEquals("topic_1", item.getTopicid());
  }

  @Test
  @DisplayName("Should construct Item without ID")
  void testItemConstructorWithoutId() {
    TestItem item = new TestItem("Test Item", "Test Description", "test_icon", "topic_1");

    assertNull(item.getId());
    assertEquals("Test Item", item.getTitle());
    assertEquals("Test Description", item.getDescription());
    assertEquals("test_icon", item.getIcon());
    assertEquals("topic_1", item.getTopicid());
  }

  @Test
  @DisplayName("Should allow setting ID")
  void testSetId() {
    TestItem item = new TestItem("Test Item", "Test Description", "test_icon", "topic_1");
    item.setId("new_id");

    assertEquals("new_id", item.getId());
  }

  @Test
  @DisplayName("Should allow setting title")
  void testSetTitle() {
    TestItem item = new TestItem("Test Item", "Test Description", "test_icon", "topic_1");
    item.setTitle("New Title");

    assertEquals("New Title", item.getTitle());
  }

  @Test
  @DisplayName("Should allow setting description")
  void testSetDescription() {
    TestItem item = new TestItem("Test Item", "Test Description", "test_icon", "topic_1");
    item.setDescription("New Description");

    assertEquals("New Description", item.getDescription());
  }

  @Test
  @DisplayName("Should allow setting icon")
  void testSetIcon() {
    TestItem item = new TestItem("Test Item", "Test Description", "test_icon", "topic_1");
    item.setIcon("new_icon");

    assertEquals("new_icon", item.getIcon());
  }

  @Test
  @DisplayName("Should allow setting topic ID")
  void testSetTopicId() {
    TestItem item = new TestItem("Test Item", "Test Description", "test_icon", "topic_1");
    item.setTopicid("new_topic");

    assertEquals("new_topic", item.getTopicid());
  }
}
