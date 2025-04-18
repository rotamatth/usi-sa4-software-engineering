package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for managing topics and their related content, including materials and
 * exercises.
 */
@Service
public class TopicService {
  private final TopicRepository topicRepository;
  private final ExerciseService exerciseService;
  private final MaterialService materialService;
  private final AttemptRepository attemptRepository;
  private final GridFsTemplate gridFsTemplate;

  @Autowired
  public TopicService(
          TopicRepository topicRepository,
          ExerciseRepository exerciseRepository,
          MaterialRepository materialRepository,
          AttemptRepository attemptRepository,
          UserService userService, GridFsTemplate gridFsTemplate) {
    this.topicRepository = topicRepository;
    this.exerciseService = new ExerciseService(exerciseRepository, attemptRepository, userService);
    this.materialService = new MaterialService(materialRepository, gridFsTemplate);
    this.attemptRepository = attemptRepository;
    this.gridFsTemplate = gridFsTemplate;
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
    var topic = new Topic(createTopicDTO.name(), new ArrayList<>());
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
            .filter(item -> item instanceof Exercise)
            .map(item -> new ExerciseDTO((Exercise) item))
            .toList();
  }

  public List<ExerciseDTO> getAllExercisesNotDraft (String topicId) {
    return topicRepository
            .findTopicWithItems(topicId)
            .map(Topic::getItems)
            .orElse(List.of())
            .stream()
            .filter(item -> item instanceof Exercise && !((Exercise) item).isDraft())
            .map(item -> new ExerciseDTO((Exercise) item))
            .toList();
  }

  /**
   * Gets all exercises from a topic by ID and returns them raw (no DTO)
   *
   * @param topicId string containing the topic's id.
   * @return list of Materials from a specified topic
   */
  public List<MaterialDTO> getAllMaterials(String topicId) {
    return topicRepository.findById(topicId)
            .map(Topic::getItems)
            .orElseGet(List::of)
            .stream()
            // Safe filtering for concrete implementations
            .filter(item -> item instanceof URLMaterial ||
                    item instanceof PDFMaterial ||
                    item instanceof MDMaterial)
            .map(item -> (Material) item)  // Cast to Material (common parent type)
            .map(MaterialDtoConverter::toDtoMain)  // Convert to MaterialDTO using the converter
            .collect(Collectors.toList());  // Collect and return the result as a list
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
    Optional<Topic> optTopic = this.getById(topicId);
    if (optTopic.isPresent()) {
      Topic topic = optTopic.get();
      Exercise newExercise = exerciseService.createEmptyExercise(topicId, createExerciseDTO);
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
  public Optional<Material> createMaterial(String topicId, CreateMaterialDTO createMaterialDTO) {
    return topicRepository.findById(topicId)
            .flatMap(topic -> {
              // Delegate material creation to materialService, which will handle saving the material
              Optional<Material> materialOpt = materialService.createMaterial(createMaterialDTO);

              materialOpt.ifPresent(material -> {
                // After the material is created and saved, associate it with the topic
                // Add the material reference (ensure it's a DBRef or ID, not the whole object)
                topic.addMaterial(material);  // Add material to topic (DBRef or ID)

                // Save the updated topic with the new material reference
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
    Map<String, Integer> completionStage = new HashMap<>();
    int pass = 0;
    int total = 0;
    List<ExerciseDTO> exerciseDTOs = this.getAllExercisesNotDraft(topicId);
    List<Attempt> attemptlst = this.attemptRepository.findByUseridContaining(userId);
    for (ExerciseDTO exercisedto : exerciseDTOs) {
      total++;
      for (Attempt attempt : attemptlst) {
        if (attempt.getExerciseid().equals(exercisedto.getId()) && attempt.getSuccessful()) {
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
    Map<TopicDTO, Integer> topicAttempts = new HashMap<>();

    List<Topic> topics = this.topicRepository.findAll();

    for (Topic topic : topics) {
      String tid = topic.getId();
      var completionStage = this.getCompletionStage(tid, userId);
      var total = completionStage.get("total");
      var pass = completionStage.get("pass");
      int totalAttempts = 0;
      List<ExerciseDTO> exerciseList = this.getAllExercises(tid);

      for (ExerciseDTO exercise : exerciseList) {
        String eid = exercise.getId();
        totalAttempts += this.attemptRepository.findByUseridAndExerciseid(userId, eid).size();
      }

      if (Objects.equals(total, pass) && total != 0) {
        TopicDTO topicDTO = new TopicDTO(topic);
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
    Optional<Topic> optTopic = this.getById(topicId);
    if (optTopic.isEmpty()) return ResponseEntity.notFound().build();
    Topic topic = optTopic.get();

    Optional<Material> optMaterial = this.materialService.getMaterial(itemId);
    Optional<Exercise> optExercise = this.exerciseService.getExercise(itemId);
    if (optMaterial.isEmpty() && optExercise.isEmpty()) return ResponseEntity.notFound().build();

    if (optMaterial.isPresent()) {
      Material material = optMaterial.get();
      boolean removed =
              topic
                      .getItems()
                      .removeIf(item -> item instanceof Material && item.getId().equals(material.getId()));
      if (!removed) return ResponseEntity.notFound().build();
      topicRepository.save(topic);
      this.materialService.deleteMaterial(material.getId());
    } else {
      Exercise exercise = optExercise.get();
      boolean removed =
              topic
                      .getItems()
                      .removeIf(item -> item instanceof Exercise && item.getId().equals(exercise.getId()));
      if (!removed) return ResponseEntity.notFound().build();
      topicRepository.save(topic);
      this.exerciseService.deleteExercise(exercise.getId());
    }

    return ResponseEntity.ok().build();
  }
}
