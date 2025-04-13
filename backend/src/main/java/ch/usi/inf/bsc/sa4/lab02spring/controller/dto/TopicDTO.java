package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import java.util.List;
/**
 * DTO representing a topic and its associated items.
 *
 * @param id    unique identifier of the topic
 * @param name  the name of the topic
 * @param items the list of items (e.g., exercises or materials) associated with the topic
 */
public record TopicDTO(String id, String name, List<Item> items) {
  /**
   * Constructs a TopicDTO from a Topic entity.
   *
   * @param topic the Topic entity to convert into a DTO
   */
  public TopicDTO(Topic topic) {
    this(topic.getId(), topic.getName(), topic.getItems());
  }
}
