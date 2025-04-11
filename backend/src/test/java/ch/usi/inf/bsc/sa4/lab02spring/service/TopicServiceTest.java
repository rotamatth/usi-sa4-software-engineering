package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TopicServiceTest {

    @Mock private TopicRepository topicRepository;
    @Mock private ExerciseRepository exerciseRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private AttemptRepository attemptRepository;
    @Mock private UserService userService;

    @Mock private MaterialService materialService;
    @Mock private ExerciseService exerciseService;

    @InjectMocks private TopicService topicService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        topicService = new TopicService(topicRepository, exerciseRepository, materialRepository, attemptRepository, userService);
    }

    @Test
    @DisplayName("Should create and return a new topic")
    void createTopic_shouldReturnSavedTopic() {
        CreateTopicDTO dto = new CreateTopicDTO("Java Basics");
        Topic expected = new Topic("Java Basics", new ArrayList<>());

        when(topicRepository.save(any(Topic.class))).thenReturn(expected);

        Topic result = topicService.createTopic(dto);

        assertEquals("Java Basics", result.getName());
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    @DisplayName("Should return all topics")
    void getAllTopics_shouldReturnTopicList() {
        List<Topic> topics = List.of(new Topic("Java", new ArrayList<>())) ;
        when(topicRepository.findAll()).thenReturn(topics);

        List<Topic> result = topicService.getAllTopics();

        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getName());
    }

    @Test
    @DisplayName("Should return all items of a topic")
    void getAllItems_shouldReturnItems() {
        String topicId = "1";
        Material material = new Material("Title", "Desc", "Content");
        material.setId("m1");
        Topic topic = new Topic("Test", new ArrayList<>(List.of(material)));

        when(topicRepository.findTopicWithItems(topicId)).thenReturn(Optional.of(topic));

        List<IdItemDTO> result = topicService.getAllItems(topicId);

        assertEquals(1, result.size());
        assertEquals("m1", result.getFirst().getId());
    }

    @Test
    @DisplayName("Should return empty list if topic not found")
    void getAllItems_shouldReturnEmptyIfTopicNotFound() {
        when(topicRepository.findTopicWithItems("404")).thenReturn(Optional.empty());

        List<IdItemDTO> result = topicService.getAllItems("404");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should create material in topic")
    void createMaterial_shouldAddMaterialToTopic() {
        String topicId = "1";
        CreateMaterialDTO dto = new CreateMaterialDTO("T", "D", "C");
        Topic topic = new Topic("Test", new ArrayList<>());
        Material newMaterial = new Material("T", "D", "C");
        newMaterial.setId("m1");

        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));
        when(materialRepository.save(any(Material.class))).thenReturn(newMaterial);

        Optional<Material> result = topicService.createMaterial(topicId, dto);

        assertTrue(result.isPresent());
        assertEquals("m1", result.get().getId());
    }

    @Test
    @DisplayName("Should return empty if topic not found on material creation")
    void createMaterial_shouldReturnEmptyIfTopicMissing() {
        when(topicRepository.findById("404")).thenReturn(Optional.empty());

        Optional<Material> result = topicService.createMaterial("404", new CreateMaterialDTO("x", "x", "x"));

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test deleteItem - Item not found")
    public void testDeleteItem_ItemNotFound() {
        String topicId = "topic1";
        String itemId = "item1";
        Topic topic = new Topic("Topic 1", List.of());

        // Mock the topicRepository
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));
        when(materialService.getMaterial(itemId)).thenReturn(Optional.empty());
        when(exerciseService.getExercise(itemId)).thenReturn(Optional.empty());

        ResponseEntity<String> response = topicService.deleteItem(topicId, itemId);

        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    @DisplayName("Test deleteItem - Material not found")
    public void testDeleteItem_MaterialNotFound() {
        String topicId = "topic1";
        String itemId = "material1";
        Topic topic = new Topic("Topic 1", List.of());

        // Mock the topicRepository to return the topic
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));

        // Mock the materialService to return an empty Optional (material not found)
        when(materialService.getMaterial(itemId)).thenReturn(Optional.empty());

        // Mock exerciseService to also return an empty Optional (not used in this case, but for completeness)
        when(exerciseService.getExercise(itemId)).thenReturn(Optional.empty());

        // Call the deleteItem method
        ResponseEntity<String> response = topicService.deleteItem(topicId, itemId);

        // Verify that the response status is 404 (not found)
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    @DisplayName("Test deleteItem - Exercise not found")
    public void testDeleteItem_ExerciseNotFound() {
        String topicId = "topic1";
        String itemId = "exercise1";
        Topic topic = new Topic("Topic 1", List.of());

        // Mock the topicRepository to return the topic
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));

        // Mock the materialService to return an empty Optional (not used in this case, but for completeness)
        when(materialService.getMaterial(itemId)).thenReturn(Optional.empty());

        // Mock exerciseService to return an empty Optional (exercise not found)
        when(exerciseService.getExercise(itemId)).thenReturn(Optional.empty());

        // Call the deleteItem method
        ResponseEntity<String> response = topicService.deleteItem(topicId, itemId);

        // Verify that the response status is 404 (not found)
        assertEquals(404, response.getStatusCodeValue());
    }
}
