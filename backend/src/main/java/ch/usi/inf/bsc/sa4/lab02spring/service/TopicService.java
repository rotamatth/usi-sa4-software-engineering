package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.*;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TopicService {
    private final TopicRepository topicRepository;
    private final ExerciseService exerciseService;
    private final MaterialService materialService;


    @Autowired
    public TopicService(TopicRepository topicRepository, ExerciseRepository exerciseRepository, MaterialRepository materialRepository, AttemptRepository attemptRepository) {
        this.topicRepository = topicRepository;
        this.exerciseService = new ExerciseService(exerciseRepository, attemptRepository);
        this.materialService = new MaterialService(materialRepository);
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
     * @param topicId string containing the topic's id.
     * @return list of IdItemDTOs from a specific topic
     */
    public List<IdItemDTO> getAllItems(String topicId) {
        return topicRepository.findTopicWithItems(topicId)
                .map(Topic::getItems)
                .orElse(List.of())
                .stream()
                .map(IdItemDTO::new)
                .toList();
    }

    /**
     * Gets all exercises from a topic by ID and returns them in ExerciseDTO format
     * @param topicId string containing the topic's id.
     * @return list of ExerciseDTO from a specified topic
     */
    public List<ExerciseDTO> getAllExercises(String topicId) {
        return topicRepository.findTopicWithItems(topicId)
                .map(Topic::getItems)
                .orElse(List.of())
                .stream()
                .filter(item -> item instanceof Exercise)
                .map(item -> new ExerciseDTO((Exercise) item))
                .toList();
    }

    /**
     * Gets all exercises from a topic by ID and returns them raw (no DTO)
     * @param topicId string containing the topic's id.
     * @return list of Materials from a specified topic
     */
    public List<Material> getAllMaterials(String topicId) {
        return topicRepository.findTopicWithItems(topicId)
                .map(Topic::getItems)
                .orElse(List.of())
                .stream()
                .filter(item -> item instanceof Material)
                .map(item -> (Material) item)
                .toList();
    }

    /**
     * Looks for a topic by its id.
     *
     * @param topicId
     * @return an optional which contains the topic with the given id if it exists, otherwise an empty optional.
     * @spec.requires <code>topicId != null</code>
     */
    public Optional<Topic> getById(String topicId) {
        return this.topicRepository.findById(topicId);
    }

    /**
     * If a topic of provided id exists, creates a new empty exercise within that topic.
     *
     * @spec.requires <code>topicId != null</code>
     */
    public Optional<Exercise> createEmptyExercise(String topicId) {
        Optional<Topic> optTopic = this.getById(topicId);
        if (optTopic.isPresent()) {
            Topic topic = optTopic.get();
            Exercise newExercise = exerciseService.createEmptyExercise();
            topic.addExercise(newExercise);
            topicRepository.save(topic);
            return Optional.of(newExercise);
        }
        return Optional.empty();
    }

    /**
     * If a topic of provided id exists, creates a new material with given body as createMaterialDTO within that topic.
     *
     * @spec.requires <code>topicId != null</code>
     */
    public Optional<Material> createMaterial(String topicId, CreateMaterialDTO createMaterialDTO) {
        Optional<Topic> optTopic = this.getById(topicId);
        if (optTopic.isPresent()) {
            Topic topic = optTopic.get();
            Material newMaterial = materialService.createMaterial(createMaterialDTO);
            topic.addMaterial(newMaterial);
            topicRepository.save(topic);
            return Optional.of(newMaterial);
        }
        return Optional.empty();
    }

    /**
     * If a topic and material of provided ids exists, deletes the given material and its DBRefs from the topic. Handling of DBRefs can be discussed later on.
     * @param topicId the topic id in which the material exists
     * @param materialId the material id of the material to be deleted
     * @return 200 for OK if deleted, else if not successful
     */
    public ResponseEntity<String> deleteMaterial(String topicId, String materialId) {
        Optional<Topic> optTopic = this.getById(topicId);
        if (optTopic.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Material> optMaterial = this.materialService.getMaterial(materialId);
        if (optMaterial.isEmpty()) return ResponseEntity.notFound().build();

        Topic topic = optTopic.get();
        Material material = optMaterial.get();

        boolean removed = topic.getItems().removeIf(item ->
                item instanceof Material && item.getId().equals(materialId)
        );
        if (removed) {
            topicRepository.save(topic);
        }
        materialService.deleteMaterial(materialId);

        return ResponseEntity.ok().build();
    }
}
