package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;

import java.util.List;

public record TopicDTO(String id, String name, List<Item> items) {

    public TopicDTO(Topic topic) {
        this(topic.getId(), topic.getName(), topic.getItems());
    }
}
