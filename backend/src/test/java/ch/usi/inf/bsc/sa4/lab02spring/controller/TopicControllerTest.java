package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicStatisticDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.model.TopicStatistic;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import ch.usi.inf.bsc.sa4.lab02spring.service.TopicService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class TopicControllerTest {

  @Mock private TopicService topicService;

  @Mock private StatisticService statisticService;

  @InjectMocks private TopicController topicController;

  @Test
  @DisplayName("getTopics should return a list of TopicDTOs")
  void testGetTopics_returnsTopicDTOList() {
    Topic topic = new Topic("1", "Test Topic", new ArrayList<>());
    when(topicService.getAllTopics()).thenReturn(List.of(topic));

    List<TopicDTO> result = topicController.getTopics();

    assertEquals(1, result.size());
    assertEquals("1", result.getFirst().id());
  }

  @Test
  @DisplayName("getTopic should return 200 OK when found")
  void testGetTopic_found() {
    Topic topic = new Topic("1", "Test Topic", new ArrayList<>());
    when(topicService.getById("1")).thenReturn(Optional.of(topic));

    ResponseEntity<TopicDTO> response = topicController.getTopic("1");

    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody()); // Ensure the body is not null
    assertEquals("1", response.getBody().id());
  }

  @Test
  @DisplayName("getTopic should return 404 when not found")
  void testGetTopic_notFound() {
    when(topicService.getById("x")).thenReturn(Optional.empty());

    ResponseEntity<TopicDTO> response = topicController.getTopic("x");

    assertEquals(404, response.getStatusCode().value());
  }

  @Test
  @DisplayName("createTopic should return a TopicDTO")
  void testCreateTopic_success() {
    CreateTopicDTO createDto = new CreateTopicDTO("My Topic");
    Topic topic = new Topic("42", "My Topic", new ArrayList<>());

    when(topicService.createTopic(createDto)).thenReturn(topic);

    TopicDTO result = topicController.createTopic(createDto);

    assertEquals("42", result.id());
    assertEquals("My Topic", result.name());
  }

  @Test
  @DisplayName("getTopicStatistics should return 404 when topic is not found")
  void testGetTopicStatistics_TopicNotFound() {
    // Arrange
    String topicId = "nonexistent";
    when(topicService.getById(topicId)).thenReturn(Optional.empty());

    // Act
    ResponseEntity<TopicStatisticDTO> response = topicController.getTopicStatistics(topicId);

    // Assert
    assertEquals(404, response.getStatusCode().value());
  }

  @Test
  @DisplayName("getTopicStatistics should return 200 with TopicStatisticDTO when topic is found")
  void testGetTopicStatistics_TopicFound() {
    // Arrange
    String topicId = "topic123";
    Topic topic = new Topic(topicId, "Test Topic", List.of());
    TopicStatistic topicStatistic = new TopicStatistic(55.0);
    when(topicService.getById(topicId)).thenReturn(Optional.of(topic));
    when(statisticService.getTopicStatistics(topicId)).thenReturn(topicStatistic);

    // Act
    ResponseEntity<TopicStatisticDTO> response = topicController.getTopicStatistics(topicId);

    // Assert
    assertTrue(response.getStatusCode().is2xxSuccessful());
    assertNotNull(response.getBody());
    assertEquals(55.0, response.getBody().averageExerciseGrade());
  }
}
