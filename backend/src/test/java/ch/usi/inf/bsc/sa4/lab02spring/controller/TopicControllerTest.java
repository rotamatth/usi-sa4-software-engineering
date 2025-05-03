package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import ch.usi.inf.bsc.sa4.lab02spring.service.TopicService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TopicController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {TopicController.class, TopicService.class})
@DisplayName("Topic Controller Tests")
class TopicControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private TopicService topicService;
  @MockitoBean private TopicRepository topicRepository;

  @Test
  @DisplayName("GET /topics should return all topics")
  void getTopics_ShouldReturnAllTopics() throws Exception {
    // Given
    List<Topic> topics =
        Arrays.asList(
            new Topic("1", "Topic 1", new ArrayList<>()),
            new Topic("2", "Topic 2", new ArrayList<>()));
    when(topicService.getAllTopics()).thenReturn(topics);

    // When/Then
    mockMvc
        .perform(get("/topics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("1"))
        .andExpect(jsonPath("$[1].id").value("2"))
        .andExpect(jsonPath("$[0].name").value("Topic 1"))
        .andExpect(jsonPath("$[1].name").value("Topic 2"));
  }

  @Test
  @DisplayName("POST /topics should create new topic")
  void createTopic_ShouldCreateNewTopic() throws Exception {
    // Given
    CreateTopicDTO createTopicDTO = new CreateTopicDTO("New Topic");
    Topic createdTopic = new Topic("123", "New Topic", new ArrayList<>());
    when(topicService.createTopic(any(CreateTopicDTO.class))).thenReturn(createdTopic);

    // When/Then
    mockMvc
        .perform(
            post("/topics")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createTopicDTO)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("123"))
        .andExpect(jsonPath("$.name").value("New Topic"));
  }

  @Test
  @DisplayName("GET /topics/{id} should return topic when exists")
  void getTopic_ShouldReturnTopic_WhenExists() throws Exception {
    // Given
    String topicId = "123";
    Topic topic = new Topic(topicId, "Test Topic", new ArrayList<>());
    when(topicService.getById(topicId)).thenReturn(Optional.of(topic));

    // When/Then
    mockMvc
        .perform(get("/topics/{id}", topicId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(topicId))
        .andExpect(jsonPath("$.name").value("Test Topic"));
  }

  @Test
  @DisplayName("GET /topics/{id} should return 404 when topic not found")
  void getTopic_ShouldReturn404_WhenNotFound() throws Exception {
    // Given
    String topicId = "123";
    when(topicService.getById(topicId)).thenReturn(Optional.empty());

    // When/Then
    mockMvc.perform(get("/topics/{id}", topicId)).andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("GET /topics/{topicId}/materials should return all materials")
  void getMaterialsFromTopic_ShouldReturnAllMaterials() throws Exception {
    // Given
    String topicId = "123";
    List<PDFMaterial> materials =
        Arrays.asList(
            new PDFMaterial("1", "PDF 1", "Desc 1", "file1", "doc1.pdf", 1024L),
            new PDFMaterial("2", "PDF 2", "Desc 2", "file2", "doc2.pdf", 2048L));
    List<MaterialDTO> materialDTOs =
        materials.stream().map(MaterialDTO::new).collect(Collectors.toList());
    when(topicService.getAllMaterials(topicId)).thenReturn(materialDTOs);

    // When/Then
    mockMvc
        .perform(get("/topics/{topicId}/materials", topicId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("1"))
        .andExpect(jsonPath("$[1].id").value("2"))
        .andExpect(jsonPath("$[0].title").value("PDF 1"))
        .andExpect(jsonPath("$[1].title").value("PDF 2"));
  }

  @Test
  @DisplayName("POST /topics/{topicId}/createMaterial should create material in topic")
  void createMaterial_ShouldCreateMaterialInTopic() throws Exception {
    // Given
    String topicId = "123";
    MockMultipartFile file =
        new MockMultipartFile(
            "file",
            "test.pdf",
            MediaType.APPLICATION_PDF_VALUE,
            "PDF content".getBytes(StandardCharsets.UTF_8));
    PDFMaterial createdMaterial =
        new PDFMaterial("456", "Test PDF", "Test Description", "fileId", "test.pdf", 1024L);
    when(topicService.createMaterial(anyString(), any(CreateMaterialDTO.class)))
        .thenReturn(Optional.of(createdMaterial));

    // When/Then
    mockMvc
        .perform(
            multipart("/topics/{topicId}/createMaterial", topicId)
                .file(file)
                .param("title", "Test PDF")
                .param("description", "Test Description"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("456"))
        .andExpect(jsonPath("$.title").value("Test PDF"))
        .andExpect(jsonPath("$.description").value("Test Description"));
  }

  @Test
  @DisplayName("DELETE /topics/{topicId}/{itemId} should delete item from topic")
  void deleteItem_ShouldDeleteItemFromTopic() throws Exception {
    // Given
    String topicId = "123";
    String itemId = "456";
    when(topicService.deleteItem(topicId, itemId))
        .thenReturn(ResponseEntity.ok("Item deleted successfully"));

    // When/Then
    mockMvc
        .perform(delete("/topics/{topicId}/{itemId}", topicId, itemId))
        .andExpect(status().isOk())
        .andExpect(content().string("Item deleted successfully"));
  }

  @Test
  @DisplayName("GET /topics/{topicId}/exercises should return all exercises")
  void getExercisesFromTopic_ShouldReturnAllExercises() throws Exception {
    // Given
    String topicId = "123";
    List<Exercise> exercises =
        Arrays.asList(
            new Exercise("1", topicId, "Exercise 1", "Desc 1", "", new ArrayList<>(), false),
            new Exercise("2", topicId, "Exercise 2", "Desc 2", "", new ArrayList<>(), false));
    List<ExerciseDTO> exerciseDTOs =
        exercises.stream().map(ExerciseDTO::new).collect(Collectors.toList());
    when(topicService.getAllExercises(topicId)).thenReturn(exerciseDTOs);

    // When/Then
    mockMvc
        .perform(get("/topics/{topicId}/exercises", topicId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("1"))
        .andExpect(jsonPath("$[1].id").value("2"))
        .andExpect(jsonPath("$[0].title").value("Exercise 1"))
        .andExpect(jsonPath("$[1].title").value("Exercise 2"));
  }

  @Test
  @DisplayName("POST /topics/{topicId}/createEmptyExercise should create exercise in topic")
  void createEmptyExercise_ShouldCreateExerciseInTopic() throws Exception {
    // Given
    String topicId = "123";
    CreateExerciseDTO createExerciseDTO =
        new CreateExerciseDTO("New Exercise", "Exercise Description");
    Exercise createdExercise =
        new Exercise(
            "456", topicId, "New Exercise", "Exercise Description", "", new ArrayList<>(), true);
    when(topicService.createEmptyExercise(anyString(), any(CreateExerciseDTO.class)))
        .thenReturn(Optional.of(createdExercise));

    // When/Then
    mockMvc
        .perform(
            post("/topics/{topicId}/createEmptyExercise", topicId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createExerciseDTO)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("456"))
        .andExpect(jsonPath("$.title").value("New Exercise"))
        .andExpect(jsonPath("$.description").value("Exercise Description"));
  }

  @Test
  @DisplayName("GET /topics/{topicId}/{userId}/completionStage should return completion stats")
  void getCompletionStage_ShouldReturnStats() throws Exception {
    // Given
    String topicId = "123";
    String userId = "456";
    Map<String, Integer> stats = new HashMap<>();
    stats.put("completed", 5);
    stats.put("total", 10);
    when(topicService.getCompletionStage(topicId, userId)).thenReturn(stats);

    // When/Then
    mockMvc
        .perform(get("/topics/{topicId}/{userId}/completionStage", topicId, userId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completed").value(5))
        .andExpect(jsonPath("$.total").value(10));
  }

  @Test
  @DisplayName("GET /topics/{uid}/topicStats should return topic statistics")
  void getTopicStats_ShouldReturnStats() throws Exception {
    // Given
    String userId = "123";
    Topic topic = new Topic("1", "Topic 1", new ArrayList<>());
    Map<TopicDTO, Integer> stats = new HashMap<>();
    stats.put(new TopicDTO(topic), 5);
    when(topicService.getCompletedTopicAttempts(userId)).thenReturn(stats);

    // When/Then
    mockMvc
        .perform(get("/topics/{uid}/topicStats", userId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").exists());
  }
}
