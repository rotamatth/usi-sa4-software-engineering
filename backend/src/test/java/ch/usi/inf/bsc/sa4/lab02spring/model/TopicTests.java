package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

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
    @DisplayName("Should return empty Optional for invalid item index")
    void testItemAtIndexInvalid() {
        Optional<Item> result = topic.itemAtIndex(-1);
        assertTrue(result.isEmpty());

        result = topic.itemAtIndex(0);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return correct item at valid index")
    void testItemAtIndexValid() {
        // Add a test material
        URLMaterial material = new URLMaterial(
            "123",
            "Test Material",
            "Description",
            "http://test.com"
        );
        items.add(material);

        Optional<Item> result = topic.itemAtIndex(0);
        assertTrue(result.isPresent());
        assertEquals(material, result.get());
    }

    @Test
    @DisplayName("Should add exercise to topic")
    void testAddExercise() {
        Exercise exercise = new Exercise(
            "123",
            "topic1",
            "Test Exercise",
            "Description",
            "icon",
            new ArrayList<>(),
            false
        );

        topic.addExercise(exercise);

        assertEquals(1, topic.getItems().size());
        assertTrue(topic.getItems().contains(exercise));
    }

    @Test
    @DisplayName("Should add material to topic")
    void testAddMaterial() {
        URLMaterial material = new URLMaterial(
            "123",
            "Test Material",
            "Description",
            "http://test.com"
        );

        topic.addMaterial(material);

        assertEquals(1, topic.getItems().size());
        assertTrue(topic.getItems().contains(material));
    }

    @Test
    @DisplayName("Should return all items in order")
    void testGetItems() {
        URLMaterial material1 = new URLMaterial(
            "123",
            "Test Material 1",
            "Description 1",
            "http://test1.com"
        );
        URLMaterial material2 = new URLMaterial(
            "456",
            "Test Material 2",
            "Description 2",
            "http://test2.com"
        );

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
        URLMaterial material = new URLMaterial(
            "123",
            "Test Material",
            "Description",
            "http://test.com"
        );
        Exercise exercise = new Exercise(
            "456",
            "topic1",
            "Test Exercise",
            "Description",
            "icon",
            new ArrayList<>(),
            false
        );

        topic.addMaterial(material);
        topic.addExercise(exercise);

        List<Item> items = topic.getItems();
        assertEquals(material, items.get(0));
        assertEquals(exercise, items.get(1));
    }
}