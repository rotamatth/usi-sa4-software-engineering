package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.IdItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/topics")
@Tag(
    name = "Topic Controller",
    description = "Everything that has to do with getting, creating and changing topics")
public class TopicController {
  private TopicService topicService;

  @Autowired
  public TopicController(TopicService topicService) {
    this.topicService = topicService;
  }

  /**
   * Returns the list of existing topics.
   *
   * @return a list of existing topics.
   */
  @GetMapping
  @Operation(
      summary = "Returns the list of existing topics.",
      description = "Returns the list of existing topics.")
  public List<TopicDTO> getTopics() {
    var topics = this.topicService.getAllTopics();
    return topics.stream().map(TopicDTO::new).toList();
  }

  /**
   * Adds a new topic.
   *
   * @param createTopicDTO the information needed to create a topic.
   * @return a 200 OK with the newly created topic DTO.
   * @spec.modifies the list of topics in the system.
   * @spec.requires nothing
   */
  @PostMapping
  @Operation(summary = "Adds a new topic", description = "Adds a new topic.")
  public TopicDTO createTopic(@RequestBody CreateTopicDTO createTopicDTO) {
    return new TopicDTO(this.topicService.createTopic(createTopicDTO));
  }

  /**
   * Returns the topic dto with the given id.
   *
   * @param id a path variable containing the topic's id.
   * @return a 200 OK if the topic exists, a 404 NOT FOUND otherwise.
   */
  @GetMapping("/{id}")
  @Operation(
      summary = "Returns the topic dto with the given id",
      description = "Returns the topic dto with the given id.")
  public ResponseEntity<TopicDTO> getTopic(@PathVariable String id) {
    return ResponseEntity.of(this.topicService.getById(id).map(TopicDTO::new));
  }

  /**
   * Returns the item dto with the given id within a topic of the given id.
   *
   * @param topicId a path variable containing the topic's id.
   * @param itemIndex a path variable containing the item's index.
   * @return a 200 OK if the item exists, a 404 NOT FOUND otherwise.
   */
  @GetMapping("/{topicId}/{itemIndex}")
  @Operation(
      summary = "Returns the item dto with the given id within a topic of the given id",
      description = "Returns the item dto with the given id within a topic of the given id.")
  public ResponseEntity<ItemDTO> getItemFromTopic(
      @PathVariable String topicId, @PathVariable int itemIndex) {
    return ResponseEntity.of(
        this.topicService
            .getById(topicId)
            .flatMap(topic -> topic.itemAtIndex(itemIndex))
            .map(ItemDTO::new));
  }

  /**
   * Returns all items of a topic as IdItemDTOs. Not standard ItemDTO because id might be needed for
   * the routing for the frontend, to be discussed.
   *
   * @param topicId a path variable containing the topic's id.
   * @return List of IdItemDTOs for a specified topic.
   */
  @GetMapping("/{topicId}/items")
  @Operation(
      summary = "Returns all items of a topic as IdItemDTOs.",
      description =
          "Returns all items of a topic as IdItemDTOs. Not standard ItemDTO because id might be needed for the routing for the frontend, to be discussed.")
  public List<IdItemDTO> getItemsFromTopic(@PathVariable String topicId) {
    return this.topicService.getAllItems(topicId);
  }

  /**
   * Returns list of all materials of a specified topic. No DTO.
   *
   * @param topicId a path variable containing the topic's id.
   * @return List of all materials of a specified topic
   */
  @GetMapping("/{topicId}/materials")
  @Operation(
      summary = "Returns list of all materials of a specified topic.",
      description = "Returns list of all materials of a specified topic. No DTO.")
  public List<MaterialDTO> getMaterialsFromTopic(@PathVariable String topicId) {
    return this.topicService.getAllMaterials(topicId).stream().map(MaterialDTO::new).toList();
  }

  /**
   * Creates a specified material (with createMaterialDTO) inside the specified topic and throws if
   * the topic does not exist.
   *
   * @param topicId a path variable containing the target topic's id
   * @param createMaterialDTO body containing information that should be stored in the newly created
   *     material
   * @return
   */
  @PostMapping("/{topicId}/createMaterial")
  @Operation(
      summary = "Creates a specified material inside of the specified topic.",
      description =
          "Creates a specified material inside of the specified topic and throws if the topic does not exist.")
  public ResponseEntity<MaterialDTO> createMaterial(
      @PathVariable String topicId, @RequestBody CreateMaterialDTO createMaterialDTO) {
    return ResponseEntity.of(
        this.topicService.createMaterial(topicId, createMaterialDTO).map(MaterialDTO::new));
  }

  /**
   * Deletes a specified material or exercise.
   *
   * @param topicId id of the topic where the material or exercise is located
   * @param itemId id of the material or exercise to be deleted
   * @return 200 if deleted, else if not successful
   */
  @DeleteMapping("/{topicId}/{itemId}")
  @Operation(
      summary = "Deletes the specified material or exercise.",
      description = "Deletes the specified material or exercise.")
  public ResponseEntity<String> deleteItem(
      @PathVariable String topicId, @PathVariable String itemId) {
    return this.topicService.deleteItem(topicId, itemId);
  }

  /**
   * Returns a list of all exercises as DTOs of a specified topic.
   *
   * @param topicId a path variable containing the topic's id.
   * @return List of all exercises of a specified topic
   */
  @GetMapping("/{topicId}/exercises")
  @Operation(
      summary = "List of all exercises of a specified topic",
      description = "Returns a list of all exercises as DTOs of a specified topic.")
  public List<ExerciseDTO> getExercisesFromTopic(@PathVariable String topicId) {
    return this.topicService.getAllExercises(topicId);
  }

  @GetMapping("/{topicId}/{userId}/completionStage")
  public ResponseEntity<Map<String, Integer>> getCompletionStage(
      @PathVariable String topicId, @PathVariable String userId) {
    Map<String, Integer> completionStage = topicService.getCompletionStage(topicId, userId);
    return ResponseEntity.ok(completionStage);
  }

  /**
   * Adds a new empty exercise to a topic.
   *
   * @param topicId a path variable containing the topic's id.
   * @param createExerciseDTO the information needed to create an exercise.
   * @spec.modifies the list of items of the topic with the given id.
   * @return a 200 OK with the newly created exercise DTO, if the topic exists. A 404 NOT FOUND
   *     otherwise.
   */
  @PostMapping("/{topicId}/createEmptyExercise")
  @Operation(
      summary = " Adds a new empty exercise to a topic.",
      description = "Adds a new empty exercise to a topic.")
  public ResponseEntity<ExerciseDTO> createEmptyExercise(
      @PathVariable String topicId, @RequestBody CreateExerciseDTO createExerciseDTO) {
    return ResponseEntity.of(
        this.topicService.createEmptyExercise(topicId, createExerciseDTO).map(ExerciseDTO::new));
  }
}
