package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;

/**
 * Data Transfer Object (DTO) representing a topic in search results.
 *
 * <p>This DTO is used to encapsulate the data of a topic, specifically its ID and name, for
 * presentation in search results. Does not include the full topic data, i.e. item in it.
 *
 * @param id the unique identifier of the topic
 * @param name the name of the topic
 */
public record SearchTopicDTO(String id, String name) {

  /**
   * Constructs a SearchTopicDTO from a Topic object.
   *
   * <p>This constructor extracts the ID and name from the provided Topic object to create a
   * SearchTopicDTO instance.
   *
   * @param topic the Topic object from which to extract data
   */
  public SearchTopicDTO(Topic topic) {
    this(topic.getId(), topic.getName());
  }
}
