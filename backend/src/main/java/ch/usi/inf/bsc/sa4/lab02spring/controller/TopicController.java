package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.IdItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicStatisticDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import ch.usi.inf.bsc.sa4.lab02spring.service.TopicService;
import ch.usi.inf.bsc.sa4.lab02spring.utils.MaterialDtoConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** REST controller for managing topics and their associated materials and exercises. */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/topics")
@Tag(
    name = "Topic Controller",
    description =
        "this is the controller endpoint for the topics, it contains all the endpoints "
            + "for the topics, materials and exercises")
public class TopicController {

  /** The TopicService instance for managing topics. */
  private final TopicService topicService;

  /** The StatisticService instance for retrieving statistics. */
  private final StatisticService statisticsService;

  /**
   * Constructor for TopicController. Used by Spring Boot to inject dependencies.
   *
   * @param topicService the TopicService instance
   * @param statisticsService the StatisticService instance
   */
  @Autowired
  public TopicController(TopicService topicService, StatisticService statisticsService) {
    this.topicService = topicService;
    this.statisticsService = statisticsService;
  }

  /**
   * Retrieves all existing topics.
   *
   * @return list of topic DTOs
   */
  @GetMapping
  @Operation(summary = "Get all topics", description = "Returns the list of existing topics.")
  public List<TopicDTO> getTopics() {
    final List<Topic> topics = this.topicService.getAllTopics();
    return topics.stream().map(TopicDTO::new).toList();
  }

  /**
   * Creates a new topic.
   *
   * @param createTopicDTO the topic creation details
   * @return the newly created topic
   */
  @PostMapping
  @Operation(summary = "Add a new topic", description = "Creates and adds a new topic.")
  public TopicDTO createTopic(@RequestBody CreateTopicDTO createTopicDTO) {
    return new TopicDTO(this.topicService.createTopic(createTopicDTO));
  }

  /**
   * Retrieves a topic by ID.
   *
   * @param id the ID of the topic
   * @return 200 OK with the topic, or 404 NOT FOUND if not found
   */
  @GetMapping("/{id}")
  @Operation(summary = "Get topic by ID", description = "Retrieves a topic by its ID.")
  public ResponseEntity<TopicDTO> getTopic(@PathVariable String id) {
    return ResponseEntity.of(this.topicService.getById(id).map(TopicDTO::new));
  }

  /**
   * Get the statistics of a specific topic.
   *
   * @param topicId the ID of the topic
   * @return 200 OK with the topic statistics, or 404 NOT FOUND if the topic does not exist
   */
  @GetMapping("/{topicId}/statistics")
  @Operation(
      summary = "Get topic statistics",
      description = "Returns the statistics of a specific topic.")
  public ResponseEntity<TopicStatisticDTO> getTopicStatistics(@PathVariable String topicId) {
    if (this.topicService.getById(topicId).isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(
        new TopicStatisticDTO(this.statisticsService.getTopicStatistics(topicId)));
  }

  /**
   * Retrieves a specific item from a topic by index.
   *
   * @param topicId the ID of the topic
   * @param itemIndex the index of the item
   * @return the item, or 404 if not found
   */
  @GetMapping("/{topicId}/{itemIndex}")
  @Operation(
      summary = "Get specific item from a topic by index",
      description = "Returns the item within the topic at the specified index.")
  public ResponseEntity<ItemDTO> getItemFromTopic(
      @PathVariable String topicId, @PathVariable int itemIndex) {
    return ResponseEntity.of(
        this.topicService
            .getById(topicId)
            .flatMap(topic -> topic.itemAtIndex(itemIndex))
            .map(ItemDTO::new));
  }

  /**
   * Retrieves all items from a topic as ID-based DTOs.
   *
   * @param topicId the ID of the topic
   * @return list of IdItemDTOs
   */
  @GetMapping("/{topicId}/items")
  @Operation(
      summary = "Get all items from a topic",
      description = "Returns all items of a topic as IdItemDTOs. Useful for routing in frontend.")
  public List<IdItemDTO> getItemsFromTopic(@PathVariable String topicId) {
    return this.topicService.getAllItems(topicId);
  }

  /**
   * Retrieves all materials from a topic.
   *
   * @param topicId the ID of the topic
   * @return list of materials
   */
  @GetMapping("/{topicId}/materials")
  @Operation(
      summary = "Get all materials from a topic",
      description = "Returns a list of all materials associated with the specified topic.")
  public List<MaterialDTO> getMaterialsFromTopic(@PathVariable String topicId) {
    return this.topicService.getAllMaterials(topicId);
  }

  /**
   * Creates a specified material (with createMaterialDTO just split up because of the file system)
   * inside the specified topic and throws if the topic does not exist.
   *
   * @param topicId a path variable containing the target topic's id
   * @return
   */
  @PostMapping("/{topicId}/createMaterial")
  @Operation(
      summary = "Creates a specified material inside of the specified topic.",
      description =
          "Creates a specified material inside of the specified topic and throws if the topic does not exist.")
  public ResponseEntity<MaterialDTO> createMaterial(
      @PathVariable String topicId,
      @RequestParam(value = "title") String title,
      @RequestParam(value = "description") String description,
      @RequestParam(value = "file", required = false) MultipartFile file,
      @RequestParam(value = "url", required = false) String url) {
    final CreateMaterialDTO createMaterialDTO =
        new CreateMaterialDTO(title, description, url, file);
    return ResponseEntity.of(
        this.topicService
            .createMaterial(topicId, createMaterialDTO)
            .map(MaterialDtoConverter::toDtoMain));
  }

  /**
   * Retrieves the statistics of completed topics for a specific user.
   *
   * @param uid the ID of the user
   * @return a map of topic statistics
   */
  @GetMapping("/{uid}/topicStats")
  public Optional<Map<TopicDTO, Integer>> getTopicStats(@PathVariable String uid) {
    final Map<TopicDTO, Integer> topicStats = topicService.getCompletedTopicAttempts(uid);
    if (topicStats.isEmpty()) {
      return Optional.empty();
    } else {
      return Optional.of(topicStats);
    }
  }

  /**
   * Deletes a specific item (material or exercise) from a topic.
   *
   * @param topicId the ID of the topic
   * @param itemId the ID of the item to delete
   * @return status message
   */
  @DeleteMapping("/{topicId}/{itemId}")
  @Operation(
      summary = "Delete a material or exercise",
      description = "Deletes a specific material or exercise from the specified topic.")
  public ResponseEntity<String> deleteItem(
      @PathVariable String topicId, @PathVariable String itemId) {
    return this.topicService.deleteItem(topicId, itemId);
  }

  /**
   * Retrieves all exercises from a specific topic.
   *
   * @param topicId the ID of the topic
   * @return list of exercises
   */
  @GetMapping("/{topicId}/exercises")
  @Operation(
      summary = "Get all exercises from a topic",
      description = "Returns a list of all exercises associated with the specified topic.")
  public List<ExerciseDTO> getExercisesFromTopic(@PathVariable String topicId) {
    return this.topicService.getAllExercises(topicId);
  }

  /**
   * Retrieves completion stats for a topic and user.
   *
   * @param topicId the ID of the topic
   * @param userId the ID of the user
   * @return a map containing completion data
   */
  @GetMapping("/{topicId}/{userId}/completionStage")
  @Operation(
      summary = "Get completion stage for topic and user",
      description = "Returns the completion progress of a user within a specific topic.")
  public ResponseEntity<Map<String, Integer>> getCompletionStage(
      @PathVariable String topicId, @PathVariable String userId) {
    final Map<String, Integer> completionStage = topicService.getCompletionStage(topicId, userId);
    return ResponseEntity.ok(completionStage);
  }

  /**
   * Creates a new empty exercise inside a topic.
   *
   * @param topicId the ID of the topic
   * @param createExerciseDTO the exercise creation details
   * @return the newly created exercise, or 404 if topic doesn't exist
   */
  @PostMapping("/{topicId}/createEmptyExercise")
  @Operation(
      summary = "Create empty exercise under topic",
      description = "Adds a new empty exercise to the specified topic.")
  public ResponseEntity<ExerciseDTO> createEmptyExercise(
      @PathVariable String topicId, @RequestBody CreateExerciseDTO createExerciseDTO) {
    return ResponseEntity.of(
        this.topicService.createEmptyExercise(topicId, createExerciseDTO).map(ExerciseDTO::new));
  }


  /**
   * Deletes a topic and all its associated items.
   *
   * @param topicId the ID of the topic to delete
   * @return ResponseEntity containing success/failure message
   */
  @DeleteMapping("/{topicId}")
  @Operation(
          summary = "Delete a topic",
          description = "Deletes a topic and all its associated items from the database.")
  public ResponseEntity<String> deleteTopic(@PathVariable String topicId) {
    return topicService.deleteTopic(topicId);
  }
}
