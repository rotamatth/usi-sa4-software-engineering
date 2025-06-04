package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SearchResultDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SearchTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.service.SearchService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class SearchControllerTest {

  @Mock private SearchService searchService;

  private SearchController searchController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    searchController = new SearchController(searchService);
  }

  @Test
  void searchByKeyword_ShouldReturnSearchResults() {
    // Arrange
    String keyword = "test";
    List<SearchTopicDTO> topics =
        Arrays.asList(
            new SearchTopicDTO("1", "Test Topic 1"), new SearchTopicDTO("2", "Test Topic 2"));

    Exercise exercise = new Exercise("Test Exercise", "Test Description");
    List<ExerciseDTO> exercises = List.of(new ExerciseDTO(exercise));
    List<String> exercisesTopicNames = List.of("Test Topic 1", "Test Topic 2");
    List<MaterialDTO> materials = new ArrayList<>();
    List<String> materialsTopicNames = List.of("Test Topic 1");

    SearchResultDTO expectedResult =
        new SearchResultDTO(topics, exercises, exercisesTopicNames, materials, materialsTopicNames);
    when(searchService.searchByKeyword(keyword)).thenReturn(expectedResult);

    // Act
    SearchResultDTO result = searchController.searchByKeyword(keyword);

    // Assert
    assertNotNull(result);
    assertEquals(expectedResult, result);
    assertEquals(2, result.getTopics().size());
    assertEquals(1, result.getExercises().size());
    assertEquals(0, result.getMaterials().size());
    assertEquals(exercisesTopicNames, result.getExercisesTopicNames());
    assertEquals(materialsTopicNames, result.getMaterialsTopicNames());

    verify(searchService).searchByKeyword(keyword);
  }

  @Test
  void searchByKeyword_WithNoResults_ShouldReturnEmptyLists() {
    // Arrange
    String keyword = "nonexistent";
    SearchResultDTO expectedResult =
        new SearchResultDTO(
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>());
    when(searchService.searchByKeyword(keyword)).thenReturn(expectedResult);

    // Act
    SearchResultDTO result = searchController.searchByKeyword(keyword);

    // Assert
    assertNotNull(result);
    assertEquals(expectedResult, result);
    assertTrue(result.getTopics().isEmpty());
    assertTrue(result.getExercises().isEmpty());
    assertTrue(result.getMaterials().isEmpty());
    assertTrue(result.getExercisesTopicNames().isEmpty());
    assertTrue(result.getMaterialsTopicNames().isEmpty());

    verify(searchService).searchByKeyword(keyword);
  }

  @Test
  void searchByKeyword_WithEmptyKeyword_ShouldReturnEmptyLists() {
    // Arrange
    String keyword = "";
    SearchResultDTO expectedResult =
        new SearchResultDTO(
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>());
    when(searchService.searchByKeyword(keyword)).thenReturn(expectedResult);

    // Act
    SearchResultDTO result = searchController.searchByKeyword(keyword);

    // Assert
    assertNotNull(result);
    assertEquals(expectedResult, result);
    assertTrue(result.getTopics().isEmpty());
    assertTrue(result.getExercises().isEmpty());
    assertTrue(result.getMaterials().isEmpty());
    assertTrue(result.getExercisesTopicNames().isEmpty());
    assertTrue(result.getMaterialsTopicNames().isEmpty());

    verify(searchService).searchByKeyword(keyword);
  }
}
