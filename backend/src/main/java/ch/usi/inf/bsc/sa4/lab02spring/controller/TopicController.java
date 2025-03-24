package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ItemDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/topics")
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
     * @param itemId a path variable containing the item's id.
     * @return a 200 OK if the item exists, a 404 NOT FOUND otherwise.
     */
    @GetMapping("/{topicId}/{itemId}")
    public ResponseEntity<ItemDTO> getItemFromTopic(@PathVariable String topicId, @PathVariable String itemId) {
        //TODO: implement this method
        return ResponseEntity.of(
                this.topicService
                        .getById(topicId)
                        .flatMap(topic -> topic.getItemById(itemId))
                        .map(ItemDTO::new)
        );
    }
}
