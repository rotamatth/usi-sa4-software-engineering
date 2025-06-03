package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object (DTO) for search results.
 *
 * <p>This class encapsulates the results of a search operation, containing lists of matching
 * topics, exercises, and materials. It is used to transfer search results from the service layer to
 * the client in a structured format.
 *
 * <p>The class maintains three separate lists: - topics: matching topic entries - exercises:
 * matching exercise entries - materials: matching material entries
 *
 * @author System Development Team
 * @version 1.0
 */
public class SearchResultDTO {
  /**
   * List of topic DTOs that match the search criteria. Each TopicDTO contains information about a
   * topic that was found during the search.
   */
  private final List<TopicDTO> topics;

  /**
   * List of exercise DTOs that match the search criteria. Each ExerciseDTO contains information
   * about an exercise that was found during the search.
   */
  private final List<ExerciseDTO> exercises;

  /**
   * List of material DTOs that match the search criteria. Each MaterialDTO contains information
   * about a material that was found during the search.
   */
  private final List<MaterialDTO> materials;

  /**
   * Constructs a new SearchResultDTO with the specified search results. This constructor
   * initializes the DTO with lists of matching topics, exercises, and materials from a search
   * operation.
   *
   * @param topics list of matching topic DTOs, can be empty but not null
   * @param exercises list of matching exercise DTOs, can be empty but not null
   * @param materials list of matching material DTOs, can be empty but not null
   * @throws IllegalArgumentException if any of the parameters is null
   */
  public SearchResultDTO(
      List<TopicDTO> topics, List<ExerciseDTO> exercises, List<MaterialDTO> materials) {
    if (topics == null || exercises == null || materials == null) {
      throw new IllegalArgumentException("Lists cannot be null");
    }
    this.topics = new ArrayList<>(topics);
    this.exercises = new ArrayList<>(exercises);
    this.materials = new ArrayList<>(materials);
  }

  public List<TopicDTO> getTopics() {
    return new ArrayList<>(topics);
  }

  public List<ExerciseDTO> getExercises() {
    return new ArrayList<>(exercises);
  }

  public List<MaterialDTO> getMaterials() {
    return new ArrayList<>(materials);
  }
}
