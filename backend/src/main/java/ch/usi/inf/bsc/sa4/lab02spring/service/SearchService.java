package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ExerciseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SearchResultDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.TopicRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

  private final ExerciseRepository exerciseRepository;
  private final MaterialRepository materialRepository;
  private final TopicRepository topicRepository;

  public SearchService(
      ExerciseRepository exerciseRepository,
      MaterialRepository materialRepository,
      TopicRepository topicRepository) {
    this.exerciseRepository = exerciseRepository;
    this.materialRepository = materialRepository;
    this.topicRepository = topicRepository;
  }

  public SearchResultDTO searchByKeyword(String keyword) {
    // Search topics
    List<TopicDTO> topics =
        topicRepository.findByNameContainingIgnoreCase(keyword).stream()
            .map(TopicDTO::new)
            .collect(Collectors.toList());

    // Search exercises
    List<ExerciseDTO> exercises =
        exerciseRepository
            .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
            .stream()
            .map(ExerciseDTO::new)
            .collect(Collectors.toList());

    // Search materials
    List<MaterialDTO> materials =
        materialRepository
            .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
            .stream()
            .map(MaterialDTO::new)
            .collect(Collectors.toList());

    return new SearchResultDTO(topics, exercises, materials);
  }
}
