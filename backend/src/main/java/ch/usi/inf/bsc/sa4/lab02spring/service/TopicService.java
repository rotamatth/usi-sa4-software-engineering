package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TopicService {
    private final TopicRepository topicRepository;

    @Autowired
    public TopicService(TopicRepository topicRepository) {
        this.topicRepository = topicRepository;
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
     * Looks for a topic by its id.
     *
     * @param topicId
     * @return an optional which contains the topic with the given id if it exists, otherwise an empty optional.
     * @spec.requires <code>topicId != null</code>
     */
    public Optional<Topic> getById(String topicId) {
        return this.topicRepository.findById(topicId);
    }
}
