package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/topics")
@Tag(name="Topic Controller", description = "Everything that has to do with getting, creating and changing topics")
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
            description = "Returns the list of existing topics."
    )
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
    @Operation(
            summary = "Adds a new topic",
            description = "Adds a new topic."
    )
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
            description = "Returns the topic dto with the given id."
    )
    public ResponseEntity<TopicDTO> getTopic(@PathVariable String id) {
        return ResponseEntity.of(
                this.topicService
                        .getById(id)
                        .map(TopicDTO::new)
        );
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
            description = "Returns the item dto with the given id within a topic of the given id."
    )
    public ResponseEntity<ItemDTO> getItemFromTopic(@PathVariable String topicId, @PathVariable int itemIndex) {
        return ResponseEntity.of(
                this.topicService
                        .getById(topicId)
                        .flatMap(topic -> topic.itemAtIndex(itemIndex))
                        .map(ItemDTO::new)
        );
    }

    /**
     * Adds a new empty exercise to a topic.
     *
     * @param topicId a path variable containing the topic's id.
     * @spec.modifies the list of items of the topic with the given id.
     * @return a 200 OK with the newly created exercise DTO, if the topic exists. A 404 NOT FOUND otherwise.
     */
    @PostMapping("/{topicId}/createEmptyExercise")
    @Operation(
            summary = " TEST - Adds a new empty exercise to a topic",
            description = "Adds a new empty exercise to a topic."
    )
    public ResponseEntity<ExerciseDTO> createEmptyExercise(@PathVariable String topicId) {
        return ResponseEntity.of(
                this.topicService
                        .createEmptyExercise(topicId)
                        .map(ExerciseDTO::new)
        );
    }
}
