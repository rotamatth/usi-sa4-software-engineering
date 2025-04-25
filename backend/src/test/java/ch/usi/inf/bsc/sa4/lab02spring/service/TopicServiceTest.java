package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.*;
import java.util.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@DisplayName("Topic Service Tests")
@ExtendWith(MockitoExtension.class)
class TopicServiceTest {
    @Mock private TopicRepository topicRepository;
    @Mock private ExerciseService exerciseService;
    @Mock private MaterialService materialService;
    @Mock private AttemptRepository attemptRepository;

    @InjectMocks private TopicService topicService;

    @Test
    @DisplayName("Should create topic and return saved topic")
    void createTopic_shouldReturnSavedTopic() {
        // Given
        String topicName = "Test Topic";
        CreateTopicDTO createTopicDTO = new CreateTopicDTO(topicName);
        Topic expectedTopic = new Topic(topicName, new ArrayList<>());
        when(topicRepository.save(any(Topic.class))).thenReturn(expectedTopic);

        // When
        Topic result = topicService.createTopic(createTopicDTO);

        // Then
        assertNotNull(result);
        assertEquals(topicName, result.getName());
        assertTrue(result.getItems().isEmpty());
        verify(topicRepository).save(any(Topic.class));
    }

    @Test
    @DisplayName("Should return all topics")
    void getAllTopics_shouldReturnTopicList() {
        // Given
        List<Topic> expectedTopics = List.of(
            new Topic("Topic 1", new ArrayList<>()),
            new Topic("Topic 2", new ArrayList<>())
        );
        when(topicRepository.findAll()).thenReturn(expectedTopics);

        // When
        List<Topic> result = topicService.getAllTopics();

        // Then
        assertEquals(expectedTopics.size(), result.size());
        assertEquals(expectedTopics, result);
        verify(topicRepository).findAll();
    }

    @Test
    @DisplayName("Should add material to topic when both exist")
    void createMaterial_shouldAddMaterialToTopic() {
        // Given
        String topicId = "topic123";
        CreateMaterialDTO createMaterialDTO = new CreateMaterialDTO("Test Material", "Description", "http://test.com", null);
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        URLMaterial material = new URLMaterial("material123", "Test Material", "Description", "http://test.com");

        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));
        when(materialService.createMaterial(createMaterialDTO)).thenReturn(Optional.of(material));
        when(topicRepository.save(any(Topic.class))).thenReturn(topic);

        // When
        Optional<AbstractMaterial> result = topicService.createMaterial(topicId, createMaterialDTO);

        // Then
        assertTrue(result.isPresent());
        assertEquals(material, result.get());
        assertTrue(topic.getItems().contains(material));
        verify(topicRepository).save(topic);
    }

    @Test
    @DisplayName("Should return empty when trying to create material for non-existent topic")
    void createMaterial_shouldReturnEmptyWhenTopicNotFound() {
        // Given
        String topicId = "nonexistent";
        CreateMaterialDTO createMaterialDTO = new CreateMaterialDTO("Test", "Description", "http://test.com", null);
        when(topicRepository.findById(topicId)).thenReturn(Optional.empty());

        // When
        Optional<AbstractMaterial> result = topicService.createMaterial(topicId, createMaterialDTO);

        // Then
        assertTrue(result.isEmpty());
        verify(topicRepository).findById(topicId);
        verifyNoMoreInteractions(materialService);
        verifyNoMoreInteractions(topicRepository);
    }

    @Test
    @DisplayName("Should return all materials in topic")
    void getAllMaterials_shouldReturnAllMaterials() {
        // Given
        String topicId = "topic123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        URLMaterial material1 = new URLMaterial("m1", "Material 1", "Desc 1", "http://test1.com");
        URLMaterial material2 = new URLMaterial("m2", "Material 2", "Desc 2", "http://test2.com");
        topic.addMaterial(material1);
        topic.addMaterial(material2);

        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));

        // When
        List<MaterialDTO> materials = topicService.getAllMaterials(topicId);

        // Then
        assertEquals(2, materials.size());
        verify(topicRepository).findById(topicId);
    }

    @Test
    @DisplayName("Should add exercise to topic when both exist")
    void createEmptyExercise_shouldAddExerciseToTopic() {
        // Given
        String topicId = "topic123";
        CreateExerciseDTO createExerciseDTO = new CreateExerciseDTO("Test Exercise", "Description");
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        Exercise exercise = new Exercise("exercise123", topicId, "Test Exercise", "Description", "", new ArrayList<>(), true);

        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));
        when(exerciseService.createEmptyExercise(topicId, createExerciseDTO)).thenReturn(exercise);
        when(topicRepository.save(any(Topic.class))).thenReturn(topic);

        // When
        Optional<Exercise> result = topicService.createEmptyExercise(topicId, createExerciseDTO);

        // Then
        assertTrue(result.isPresent());
        assertEquals(exercise, result.get());
        assertTrue(topic.getItems().contains(exercise));
        verify(topicRepository).save(topic);
    }

    @Test
    @DisplayName("Should return empty when trying to create exercise for non-existent topic")
    void createEmptyExercise_shouldReturnEmptyWhenTopicNotFound() {
        // Given
        String topicId = "nonexistent";
        CreateExerciseDTO createExerciseDTO = new CreateExerciseDTO("Test", "Description");
        when(topicRepository.findById(topicId)).thenReturn(Optional.empty());

        // When
        Optional<Exercise> result = topicService.createEmptyExercise(topicId, createExerciseDTO);

        // Then
        assertTrue(result.isEmpty());
        verify(topicRepository).findById(topicId);
        verifyNoInteractions(exerciseService);
    }

    @Test
    @DisplayName("Should return completion stage for topic")
    void getCompletionStage_shouldReturnCorrectCounts() {
        // Given
        String topicId = "topic123";
        String userId = "user123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        Exercise exercise1 = new Exercise("ex1", topicId, "Exercise 1", "Desc", "", new ArrayList<>(), false);
        Exercise exercise2 = new Exercise("ex2", topicId, "Exercise 2", "Desc", "", new ArrayList<>(), false);
        topic.addExercise(exercise1);
        topic.addExercise(exercise2);
        
        List<Attempt> attempts = Arrays.asList(
            createSuccessfulAttempt(userId, "ex1"),
            createSuccessfulAttempt(userId, "ex2")
        );

        when(topicRepository.findTopicWithItems(topicId)).thenReturn(Optional.of(topic));
        when(attemptRepository.findByUseridContaining(userId)).thenReturn(attempts);

        // When
        Map<String, Integer> result = topicService.getCompletionStage(topicId, userId);

        // Then
        assertEquals(2, result.get("total"));
        assertEquals(2, result.get("pass"));
    }

    @Test
    @DisplayName("Should delete material from topic")
    void deleteItem_shouldDeleteMaterialAndReturnOk() {
        // Given
        String topicId = "topic123";
        String materialId = "material123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        URLMaterial material = new URLMaterial(materialId, "Test Material", "Description", "http://test.com");
        topic.addMaterial(material);

        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));
        when(materialService.getMaterial(materialId)).thenReturn(Optional.of(material));
        when(topicRepository.save(any(Topic.class))).thenReturn(topic);

        // When
        ResponseEntity<String> response = topicService.deleteItem(topicId, materialId);

        // Then
        assertEquals(200, response.getStatusCode().value());
        verify(materialService).deleteMaterial(materialId);
        verify(topicRepository).save(topic);
        assertFalse(topic.getItems().contains(material));
    }

    @Test
    @DisplayName("Should delete exercise from topic")
    void deleteItem_shouldDeleteExerciseAndReturnOk() {
        // Given
        String topicId = "topic123";
        String exerciseId = "exercise123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        Exercise exercise = new Exercise(exerciseId, topicId, "Test Exercise", "Description", "", new ArrayList<>(), false);
        topic.addExercise(exercise);

        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));
        when(exerciseService.getExercise(exerciseId)).thenReturn(Optional.of(exercise));
        when(topicRepository.save(any(Topic.class))).thenReturn(topic);

        // When
        ResponseEntity<String> response = topicService.deleteItem(topicId, exerciseId);

        // Then
        assertEquals(200, response.getStatusCode().value());
        verify(exerciseService).deleteExercise(exerciseId);
        verify(topicRepository).save(topic);
        assertFalse(topic.getItems().contains(exercise));
    }

    @Test
    @DisplayName("Should return not found when deleting item from non-existent topic")
    void deleteItem_shouldReturnNotFoundForNonExistentTopic() {
        // Given
        String topicId = "nonexistent";
        String itemId = "item123";
        when(topicRepository.findById(topicId)).thenReturn(Optional.empty());

        // When
        ResponseEntity<String> response = topicService.deleteItem(topicId, itemId);

        // Then
        assertEquals(404, response.getStatusCode().value());
        verifyNoMoreInteractions(materialService, exerciseService);
    }

    @Test
    @DisplayName("Should return all exercises in topic")
    void getAllExercises_shouldReturnAllExercises() {
        // Given
        String topicId = "topic123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        Exercise exercise1 = new Exercise("ex1", topicId, "Exercise 1", "Desc", "", new ArrayList<>(), true);
        Exercise exercise2 = new Exercise("ex2", topicId, "Exercise 2", "Desc", "", new ArrayList<>(), false);
        topic.addExercise(exercise1);
        topic.addExercise(exercise2);

        when(topicRepository.findTopicWithItems(topicId)).thenReturn(Optional.of(topic));

        // When
        List<ExerciseDTO> exercises = topicService.getAllExercises(topicId);

        // Then
        assertEquals(2, exercises.size());
        verify(topicRepository).findTopicWithItems(topicId);
    }

    @Test
    @DisplayName("Should return only non-draft exercises in topic")
    void getAllExercisesNotDraft_shouldReturnOnlyNonDraftExercises() {
        // Given
        String topicId = "topic123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        Exercise draftExercise = new Exercise("ex1", topicId, "Exercise 1", "Desc", "", new ArrayList<>(), true);
        Exercise publishedExercise = new Exercise("ex2", topicId, "Exercise 2", "Desc", "", new ArrayList<>(), false);
        topic.addExercise(draftExercise);
        topic.addExercise(publishedExercise);

        when(topicRepository.findTopicWithItems(topicId)).thenReturn(Optional.of(topic));

        // When
        List<ExerciseDTO> exercises = topicService.getAllExercisesNotDraft(topicId);

        // Then
        assertEquals(1, exercises.size());
        assertEquals(publishedExercise.getId(), exercises.get(0).getId());
        verify(topicRepository).findTopicWithItems(topicId);
    }

    @Test
    @DisplayName("Should return completed topic attempts")
    void getCompletedTopicAttempts_shouldReturnCompletedTopicsWithAttempts() {
        // Given
        String userId = "user123";
        Topic topic1 = new Topic("topic1", "Topic 1", new ArrayList<>());
        Topic topic2 = new Topic("topic2", "Topic 2", new ArrayList<>());

        Exercise exercise1 = new Exercise("ex1", "topic1", "Exercise 1", "Desc", "", new ArrayList<>(), false);
        Exercise exercise2 = new Exercise("ex2", "topic1", "Exercise 2", "Desc", "", new ArrayList<>(), false);
        topic1.addExercise(exercise1);
        topic1.addExercise(exercise2);

        List<Topic> topics = Arrays.asList(topic1, topic2);
        List<Attempt> attempts = Arrays.asList(
            createSuccessfulAttempt(userId, "ex1"),
            createSuccessfulAttempt(userId, "ex2")
        );

        when(topicRepository.findAll()).thenReturn(topics);
        when(topicRepository.findTopicWithItems(anyString())).thenReturn(Optional.of(topic1));
        when(attemptRepository.findByUseridContaining(userId)).thenReturn(attempts);
        when(attemptRepository.findByUseridAndExerciseid(eq(userId), anyString())).thenReturn(attempts);

        // When
        Map<TopicDTO, Integer> result = topicService.getCompletedTopicAttempts(userId);

        // Then
        assertEquals(1, result.size());
        TopicDTO completedTopic = result.keySet().iterator().next();
        assertEquals(topic1.getName(), completedTopic.name());
        assertEquals(2, result.get(completedTopic));
    }

    @Test
    @DisplayName("Should get topic by ID")
    void getById_shouldReturnTopic() {
        // Given
        String topicId = "topic123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(topic));

        // When
        Optional<Topic> result = topicService.getById(topicId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(topic, result.get());
        verify(topicRepository).findById(topicId);
    }

    @Test
    @DisplayName("Should return all items in topic")
    void getAllItems_shouldReturnAllItems() {
        // Given
        String topicId = "topic123";
        Topic topic = new Topic("Test Topic", new ArrayList<>());
        Exercise exercise = new Exercise("ex1", topicId, "Exercise 1", "Desc", "", new ArrayList<>(), false);
        URLMaterial material = new URLMaterial("m1", "Material 1", "Desc 1", "http://test.com");
        topic.addExercise(exercise);
        topic.addMaterial(material);

        when(topicRepository.findTopicWithItems(topicId)).thenReturn(Optional.of(topic));

        // When
        List<IdItemDTO> items = topicService.getAllItems(topicId);

        // Then
        assertEquals(2, items.size());
        verify(topicRepository).findTopicWithItems(topicId);
    }

    private Attempt createSuccessfulAttempt(String userId, String exerciseId) {
        Attempt attempt = new Attempt(userId, exerciseId, new ArrayList<>());
        attempt.setSuccessful(true);
        return attempt;
    }
}