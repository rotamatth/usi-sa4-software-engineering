package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SearchResultDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class SearchServiceTest {

  @Mock private ExerciseRepository exerciseRepository;
  @Mock private MaterialRepository materialRepository;
  @Mock private TopicRepository topicRepository;

  private SearchService searchService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    searchService = new SearchService(exerciseRepository, materialRepository, topicRepository);
  }

  @Test
  void searchByKeyword_ShouldReturnAllMatchingResults() {
    // Arrange
    String keyword = "test";
    
    Topic topic1 = new Topic("Test Topic 1", new ArrayList<>());
    Topic topic2 = new Topic("Test Topic 2", new ArrayList<>());
    List<Topic> topics = Arrays.asList(topic1, topic2);
    
    Exercise exercise = new Exercise("Test Exercise", "Test Description");
    List<Exercise> exercises = Arrays.asList(exercise);

    when(topicRepository.findByNameContainingIgnoreCase(keyword)).thenReturn(topics);
    when(exerciseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword))
        .thenReturn(exercises);
    when(materialRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword))
        .thenReturn(new ArrayList<>());

    // Act
    SearchResultDTO result = searchService.searchByKeyword(keyword);

    // Assert
    assertNotNull(result);
    assertEquals(2, result.getTopics().size());
    assertEquals(1, result.getExercises().size());
    assertEquals(0, result.getMaterials().size());
    
    verify(topicRepository).findByNameContainingIgnoreCase(keyword);
    verify(exerciseRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    verify(materialRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
  }

  @Test
  void searchByKeyword_WithNoResults_ShouldReturnEmptyLists() {
    // Arrange
    String keyword = "nonexistent";
    
    when(topicRepository.findByNameContainingIgnoreCase(keyword)).thenReturn(List.of());
    when(exerciseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword))
        .thenReturn(List.of());
    when(materialRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword))
        .thenReturn(List.of());

    // Act
    SearchResultDTO result = searchService.searchByKeyword(keyword);

    // Assert
    assertNotNull(result);
    assertTrue(result.getTopics().isEmpty());
    assertTrue(result.getExercises().isEmpty());
    assertTrue(result.getMaterials().isEmpty());
  }
} 