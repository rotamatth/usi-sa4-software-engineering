package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.IdItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.Item;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import ch.usi.inf.bsc.sa4.lab02spring.utils.MaterialDtoConverter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for managing topics and their related content, including materials and
 * exercises.
 */
@Service
public class TopicService {

  /** Logger for logging messages and errors. */
  private static final Logger LOGGER = LoggerFactory.getLogger(TopicService.class);

  /** Repository for managing Topic entities in the database. */
  private final TopicRepository topicRepository;

  /** Service for managing Exercise-related operations. */
  private final ExerciseService exerciseService;

  /** Service for managing Material-related operations. */
  private final MaterialService materialService;

  /** Repository for managing Attempt entities in the database. */
  private final AttemptRepository attemptRepository;

  /**
   * Constructs a new TopicService with the required dependencies.
   *
   * @param topicRepository repository for managing Topic entities
   * @param exerciseService service for managing Exercise operations
   * @param materialService service for managing Material operations
   * @param attemptRepository repository for managing Attempt entities
   */
  @Autowired
  public TopicService(
      TopicRepository topicRepository,
      ExerciseService exerciseService,
      MaterialService materialService,
      AttemptRepository attemptRepository) {
    this.topicRepository = topicRepository;
    this.exerciseService = exerciseService;
    this.materialService = materialService;
    this.attemptRepository = attemptRepository;
  }

  /**
   * Returns all existing topics.
   *
   * @return a list of all existing topics.
   */
  public List<Topic> getAllTopics() {
    return this.topicRepository.findAll();
  }

  /**
   * Creates a new topic and persists it in the DB.
   *
   * @param createTopicDTO the data to create a new topic.
   * @return the newly created topic.
   * @spec.requires <code>createTopicDTO != null</code>
   */
  public Topic createTopic(CreateTopicDTO createTopicDTO) {
    final var topic = new Topic(createTopicDTO.name(), new ArrayList<>());
    return this.topicRepository.save(topic);
  }

  /**
   * Gets all items from a topic by ID and returns them in IdItemDTO format
   *
   * @param topicId string containing the topic's id.
   * @return list of IdItemDTOs from a specific topic
   */
  public List<IdItemDTO> getAllItems(String topicId) {
    return topicRepository
        .findTopicWithItems(topicId)
        .map(Topic::getItems)
        .orElse(List.of())
        .stream()
        .map(IdItemDTO::new)
        .toList();
  }

  /**
   * Gets all exercises from a topic by ID and returns them in ExerciseDTO format
   *
   * @param topicId string containing the topic's id.
   * @return list of ExerciseDTO from a specified topic
   */
  public List<ExerciseDTO> getAllExercises(String topicId) {
    return topicRepository
        .findTopicWithItems(topicId)
        .map(Topic::getItems)
        .orElse(List.of())
        .stream()
        .filter(Exercise.class::isInstance)
        .map(item -> new ExerciseDTO((Exercise) item))
        .toList();
  }

  /**
   * Retrieves all non-draft exercises from a specific topic.
   *
   * @param topicId the ID of the topic
   * @return a list of non-draft exercises in Exercise format from the specified topic
   */
  public List<Exercise> getAllExercisesNotDraft(String topicId) {
    return topicRepository
        .findTopicWithItems(topicId)
        .map(Topic::getItems)
        .orElse(List.of())
        .stream()
        .filter(Exercise.class::isInstance)
        .filter(exercise -> !((Exercise) exercise).isDraft())
        .map(Exercise.class::cast)
        .toList();
  }

  /**
   * Gets all exercises from a topic by ID and returns them raw (no DTO)
   *
   * @param topicId string containing the topic's id.
   * @return list of Materials from a specified topic
   */
  public List<MaterialDTO> getAllMaterials(String topicId) {
    return topicRepository.findById(topicId).map(Topic::getItems).orElseGet(List::of).stream()
        .filter(
            item ->
                item instanceof URLMaterial
                    || item instanceof PDFMaterial
                    || item instanceof MDMaterial)
        .map(AbstractMaterial.class::cast)
        .map(MaterialDtoConverter::toDtoMain)
        .toList();
  }

  /**
   * Looks for a topic by its id.
   *
   * @param topicId the ID of the topic to retrieve
   * @return an optional which contains the topic with the given id if it exists, otherwise an empty
   *     optional.
   * @spec.requires <code>topicId != null</code>
   */
  public Optional<Topic> getById(String topicId) {
    return this.topicRepository.findById(topicId);
  }

  /**
   * If a topic of provided id exists, creates a new empty exercise within that topic.
   *
   * @spec.requires <code>topicId != null</code> and <code>createExerciseDTO != null</code>
   */
  public Optional<Exercise> createEmptyExercise(
      String topicId, CreateExerciseDTO createExerciseDTO) {
    final Optional<Topic> optTopic = this.getById(topicId);
    if (optTopic.isPresent()) {
      final Topic topic = optTopic.get();
      final Exercise newExercise = exerciseService.createEmptyExercise(topicId, createExerciseDTO);
      topic.addExercise(newExercise);
      topicRepository.save(topic);
      return Optional.of(newExercise);
    }
    return Optional.empty();
  }

  /**
   * If a topic of provided id exists, creates a new material with given body as createMaterialDTO
   * within that topic.
   *
   * @spec.requires <code>topicId != null</code>
   */
  public Optional<AbstractMaterial> createMaterial(
      String topicId, CreateMaterialDTO createMaterialDTO) {
    return topicRepository
        .findById(topicId)
        .flatMap(
            (Topic topic) -> {
              final Optional<AbstractMaterial> materialOpt =
                  materialService.createMaterial(createMaterialDTO);

              materialOpt.ifPresent(
                  (AbstractMaterial material) -> {
                    final Optional<AbstractMaterial> materialWithId =
                        materialService.setTopicid(material.getId(), topicId);
                    if (materialWithId.isPresent()) {
                      material = materialWithId.get();
                    } else {
                      LOGGER.error("Failed to set topic ID for material: {}", material.getId());
                      return;
                    }
                    topic.addMaterial(material);
                    topicRepository.save(topic);
                  });

              return materialOpt;
            });
  }

  /**
   * Calculates the number of exercises in a topic that a user has successfully completed.
   *
   * @param topicId the ID of the topic
   * @param userId the ID of the user
   * @return a map with keys "pass" (number of successful attempts) and "total" (total exercises)
   */
  public Map<String, Integer> getCompletionStage(String topicId, String userId) {
    final Map<String, Integer> completionStage = new ConcurrentHashMap<>();
    int pass = 0;
    int total = 0;
    final List<Exercise> exercises = this.getAllExercisesNotDraft(topicId);
    final List<Attempt> attemptlst = this.attemptRepository.findByUseridContaining(userId);
    for (final Exercise exercise : exercises) {
      total++;
      for (final Attempt attempt : attemptlst) {
        if (attempt.getExerciseid().equals(exercise.getId()) && attempt.isSuccessful()) {
          pass++;
          break;
        }
      }
    }
    completionStage.put("pass", pass);
    completionStage.put("total", total);
    return completionStage;
  }

  /**
   * Returns the total number of attempts for each completed topic for a given user.
   *
   * @param userId the ID of the user
   * @return topicAttempts, a map with the completed topic and the total number of attempts
   */
  public Map<TopicDTO, Integer> getCompletedTopicAttempts(String userId) {
    final Map<TopicDTO, Integer> topicAttempts = new ConcurrentHashMap<>();

    final List<Topic> topics = this.topicRepository.findAll();

    for (final Topic topic : topics) {
      final String tid = topic.getId();
      final var completionStage = this.getCompletionStage(tid, userId);
      final var total = completionStage.get("total");
      final var pass = completionStage.get("pass");
      int totalAttempts = 0;
      final List<ExerciseDTO> exerciseList = this.getAllExercises(tid);

      for (final ExerciseDTO exercise : exerciseList) {
        final String eid = exercise.getId();
        totalAttempts += this.attemptRepository.findByUseridAndExerciseid(userId, eid).size();
      }
      final TopicDTO topicDTO = new TopicDTO(topic);
      if (Objects.equals(total, pass) && total != 0) {
        topicAttempts.put(topicDTO, totalAttempts);
      }
    }
    return topicAttempts;
  }

  /**
   * If a topic and material/exercise of provided ids exist and the material/exercise is in the
   * topic, deletes the given material/exercise and its DBRef from the topic.
   *
   * @param topicId the topic id in which the material/exercise exists
   * @param itemId the id of the material/exercise to be deleted
   * @return 200 for OK if deleted, else if not successful
   */
  public ResponseEntity<String> deleteItem(String topicId, String itemId) {
    final Optional<Topic> optTopic = this.getById(topicId);
    if (optTopic.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    final Topic topic = optTopic.get();
    final Optional<AbstractMaterial> optMaterial = this.materialService.getMaterial(itemId);
    final Optional<Exercise> optExercise = this.exerciseService.getExercise(itemId);

    final ResponseEntity<String> response;

    if (optMaterial.isPresent()) {
      final AbstractMaterial material = optMaterial.get();
      final boolean removed =
          topic
              .getItems()
              .removeIf(
                  item ->
                      item instanceof AbstractMaterial && item.getId().equals(material.getId()));

      if (removed) {
        topicRepository.save(topic);
        this.materialService.deleteMaterial(material.getId());
        response = ResponseEntity.ok().build();
      } else {
        response = ResponseEntity.notFound().build();
      }
    } else if (optExercise.isPresent()) {
      final Exercise exercise = optExercise.get();
      final boolean removed =
          topic
              .getItems()
              .removeIf(item -> item instanceof Exercise && item.getId().equals(exercise.getId()));

      if (removed) {
        topicRepository.save(topic);
        this.exerciseService.deleteExercise(exercise.getId());
        response = ResponseEntity.ok().build();
      } else {
        response = ResponseEntity.notFound().build();
      }
    } else {
      response = ResponseEntity.notFound().build();
    }

    return response;
  }

  /**
   * Removes a topic and all its associated items (exercises and materials) from the database. This
   * operation will: 1. Delete all exercises within the topic 2. Delete all materials within the
   * topic 3. Remove the topic itself
   *
   * @param topicId the unique identifier of the topic to be deleted
   * @return ResponseEntity with status 200 (OK) if the topic was successfully deleted, or status
   *     404 (Not Found) if the topic doesn't exist
   */
  public ResponseEntity<String> deleteTopic(String topicId) {
    final Optional<Topic> optTopic = this.getById(topicId);
    if (optTopic.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    final Topic topic = optTopic.get();
    topic
        .getItems()
        .forEach(
            (Item item) -> {
              try {
                deleteItem(topicId, item.getId());
              } catch (Exception e) {
                LOGGER.error("Error deleting item {} from topic {}", item.getId(), topicId, e);
              }
            });

    topicRepository.deleteById(topicId);
    return ResponseEntity.ok().build();
  }
}
