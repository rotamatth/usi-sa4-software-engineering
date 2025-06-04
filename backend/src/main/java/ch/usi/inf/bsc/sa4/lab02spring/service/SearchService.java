package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SearchResultDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for handling search operations across the application.
 *
 * <p>This service provides functionality to search for topics, exercises, and materials using
 * keywords. It performs case-insensitive searches across multiple repositories and returns the
 * results in a structured DTO format.
 *
 * <p>The service coordinates searches across: - Topics repository - Exercises repository -
 * Materials repository
 *
 * @author System Development Team
 * @version 1.0
 */
@Service
public class SearchService {

  /**
   * Repository for accessing and searching exercise data. Used to find exercises matching search
   * criteria in their title or description.
   */
  private final ExerciseRepository exerciseRepository;

  /**
   * Repository for accessing and searching material data. Used to find materials matching search
   * criteria in their title or description.
   */
  private final MaterialRepository materialRepository;

  /**
   * Repository for accessing and searching topic data. Used to find topics matching search criteria
   * in their name.
   */
  private final TopicRepository topicRepository;

  /**
   * Constructs a new SearchService with the required repositories. This constructor is used for
   * dependency injection of the repositories needed to perform searches across different types of
   * content.
   *
   * @param exerciseRepository repository for exercise data access
   * @param materialRepository repository for material data access
   * @param topicRepository repository for topic data access
   * @throws IllegalArgumentException if any of the repositories is null
   */
  public SearchService(
      ExerciseRepository exerciseRepository,
      MaterialRepository materialRepository,
      TopicRepository topicRepository) {
    this.exerciseRepository = exerciseRepository;
    this.materialRepository = materialRepository;
    this.topicRepository = topicRepository;
  }

  /**
   * Searches for topics, exercises, and materials that match the given keyword. The search is
   * performed case-insensitively across all repositories.
   *
   * @param keyword the search term to look for in topics, exercises, and materials
   * @return SearchResultDTO containing lists of matching topics, exercises, and materials
   */
  public SearchResultDTO searchByKeyword(String keyword) {
    // Search topics
    final List<TopicDTO> topics =
        topicRepository.findByNameContainingIgnoreCase(keyword).stream()
            .map(TopicDTO::new)
            .collect(Collectors.toList());

    // Search exercises
    final List<ExerciseDTO> exercises =
        exerciseRepository
            .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
            .stream()
            .map(ExerciseDTO::new)
            .collect(Collectors.toList());

    // Extract topic names from exercises
    final List<String> exercisesTopicNames =
        exercises.stream()
            .map(
                (ExerciseDTO e) -> {
                  Optional<Topic> t = topicRepository.findById(e.getTopicid());
                  if (t.isPresent()) {
                    return t.get().getName();
                  } else {
                    return "no topic found";
                  }
                })
            .distinct()
            .collect(Collectors.toList());

    // Search materials
    final List<MaterialDTO> materials =
        materialRepository
            .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
            .stream()
            .map(MaterialDTO::new)
            .collect(Collectors.toList());

    // Extract topic names from materials
    final List<String> materialsTopicNames =
        materials.stream()
            .map(
                (MaterialDTO m) -> {
                  Optional<Topic> t = topicRepository.findById(m.getTopicid());
                  if (t.isPresent()) {
                    return t.get().getName();
                  } else {
                    return "no topic found";
                  }
                })
            .distinct()
            .collect(Collectors.toList());

    return new SearchResultDTO(
        topics, exercises, exercisesTopicNames, materials, materialsTopicNames);
  }
}
