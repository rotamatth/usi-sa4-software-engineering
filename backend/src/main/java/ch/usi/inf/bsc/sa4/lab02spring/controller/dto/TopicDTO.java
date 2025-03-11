package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;

public record TopicDTO(String id, String name) {

    public TopicDTO(Topic topic) {
        this(topic.getId(), topic.getName());
    }
}
