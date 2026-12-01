package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Topic Model Tests")
class TopicTests {

  private Topic topic;
  private List<Item> items;

  @BeforeEach
  void setUp() {
    items = new ArrayList<>();
    topic = new Topic("Test Topic", items);
  }

  @Test
  @DisplayName("Should construct Topic with name and empty items")
  void testTopicConstructor() {
    assertEquals("Test Topic", topic.getName());
    assertTrue(topic.getItems().isEmpty());
  }

  @Test
  @DisplayName("Should return correct item at valid index")
  void testItemAtIndexValid() {
    // Arrange
    URLMaterial material =
        new URLMaterial("123", "Test Material", "Description", "http://test.com");
    topic.addMaterial(material);

    // Act
    Optional<Item> result = topic.itemAtIndex(0);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(material, result.get());
  }

  @Test
  @DisplayName("Should create topic with ID using persistence constructor")
  void testPersistenceConstructor() {
    // Arrange
    String id = "topic-123";
    String name = "Persistence Topic";
    List<Item> itemsList = new ArrayList<>();
    URLMaterial material =
        new URLMaterial("mat-123", "Test Material", "Description", "http://test.com");
    itemsList.add(material);

    // Act
    Topic persistenceTopic = new Topic(id, name, itemsList);

    // Assert
    assertEquals(id, persistenceTopic.getId());
    assertEquals(name, persistenceTopic.getName());
    assertEquals(1, persistenceTopic.getItems().size());
    assertEquals(material, persistenceTopic.getItems().get(0));
  }

  @Test
  @DisplayName("Should provide defensive copy of items in constructor")
  void testDefensiveCopyInConstructor() {
    // Arrange
    List<Item> originalItems = new ArrayList<>();
    URLMaterial material1 = new URLMaterial("123", "Material 1", "Description", "http://test1.com");
    originalItems.add(material1);

    // Act
    Topic defensiveTopic = new Topic("Defensive Topic", originalItems);
    URLMaterial material2 = new URLMaterial("456", "Material 2", "Description", "http://test2.com");
    originalItems.add(material2); // Modify the original list

    // Assert
    assertEquals(1, defensiveTopic.getItems().size());
    assertEquals(material1, defensiveTopic.getItems().get(0));
    assertFalse(defensiveTopic.getItems().contains(material2));
  }

  @Test
  @DisplayName("Should provide defensive copy in getItems method")
  void testDefensiveCopyInGetItems() {
    // Arrange
    URLMaterial material =
        new URLMaterial("123", "Test Material", "Description", "http://test.com");
    topic.addMaterial(material);

    // Act
    List<Item> retrievedItems = topic.getItems();
    retrievedItems.clear(); // Try to modify the returned list

    // Assert
    assertEquals(1, topic.getItems().size()); // Original list should remain unchanged
    assertEquals(material, topic.getItems().get(0));
  }

  @Test
  @DisplayName("Should handle multiple different item types")
  void testMultipleItemTypes() {
    // Arrange
    URLMaterial urlMaterial =
        new URLMaterial("123", "URL Material", "URL Description", "http://test.com");
    Exercise exercise =
        new Exercise(
            "456",
            "topic1",
            "Test Exercise",
            "Exercise Description",
            "icon",
            new ArrayList<>(),
            new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<String>(), new HashSet<>()),
            false);

    // Act
    topic.addMaterial(urlMaterial);
    topic.addExercise(exercise);

    // Assert
    assertEquals(2, topic.getItems().size());
    assertEquals(urlMaterial, topic.getItems().get(0));
    assertEquals(exercise, topic.getItems().get(1));

    // Verify we can retrieve items by index
    Optional<Item> firstItem = topic.itemAtIndex(0);
    Optional<Item> secondItem = topic.itemAtIndex(1);

    assertTrue(firstItem.isPresent());
    assertTrue(secondItem.isPresent());
    assertEquals(urlMaterial, firstItem.get());
    assertEquals(exercise, secondItem.get());
  }

  @Test
  @DisplayName("Should create topic with null ID when using non-persistence constructor")
  void testNonPersistenceConstructorHasNullId() {
    // Assert
    assertNull(topic.getId());
    assertEquals("Test Topic", topic.getName());
  }

  @Test
  @DisplayName("Should return empty Optional for invalid item index")
  void testItemAtIndexInvalid() {
    Optional<Item> result = topic.itemAtIndex(-1);
    assertTrue(result.isEmpty());

    result = topic.itemAtIndex(0);
    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("Should add exercise to topic")
  void testAddExercise() {
    List<VariableQuestion> questions = new ArrayList<>();
    questions.add(new VariableQuestion(new TrueFalseQuestion("crazy test", true)));
    Exercise exercise =
        new Exercise(
            "123",
            "topic1",
            "Test Exercise",
            "Description",
            "icon",
            questions,
            new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<String>(), new HashSet<>()),
            false);
    topic.addExercise(exercise);

    assertEquals(1, topic.getItems().size());
    assertTrue(topic.getItems().contains(exercise));
  }

  @Test
  @DisplayName("Should add material to topic")
  void testAddMaterial() {
    URLMaterial material =
        new URLMaterial("123", "Test Material", "Description", "http://test.com");

    topic.addMaterial(material);

    assertEquals(1, topic.getItems().size());
    assertTrue(topic.getItems().contains(material));
  }

  @Test
  @DisplayName("Should return all items in order")
  void testGetItems() {
    URLMaterial material1 =
        new URLMaterial("123", "Test Material 1", "Description 1", "http://test1.com");
    URLMaterial material2 =
        new URLMaterial("456", "Test Material 2", "Description 2", "http://test2.com");

    topic.addMaterial(material1);
    topic.addMaterial(material2);

    List<Item> retrievedItems = topic.getItems();
    assertEquals(2, retrievedItems.size());
    assertEquals(material1, retrievedItems.get(0));
    assertEquals(material2, retrievedItems.get(1));
  }

  @Test
  @DisplayName("Should maintain item order")
  void testItemOrder() {
    URLMaterial material =
        new URLMaterial("123", "Test Material", "Description", "http://test.com");
    Exercise exercise =
        new Exercise(
            "456",
            "topic1",
            "Test Exercise",
            "Description",
            "icon",
            new ArrayList<VariableQuestion>(),
            new ExerciseStatistic(0, 0, 0, 0.0, new ArrayList<String>(), new HashSet<>()),
            false);

    topic.addMaterial(material);
    topic.addExercise(exercise);

    List<Item> items = topic.getItems();
    assertEquals(material, items.get(0));
    assertEquals(exercise, items.get(1));
  }
}
