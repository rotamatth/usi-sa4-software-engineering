package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.util.List;

public class SearchResultDTO {
  private List<TopicDTO> topics;
  private List<ExerciseDTO> exercises;
  private List<MaterialDTO> materials;

  public SearchResultDTO(
      List<TopicDTO> topics, List<ExerciseDTO> exercises, List<MaterialDTO> materials) {
    this.topics = topics;
    this.exercises = exercises;
    this.materials = materials;
  }

  public List<TopicDTO> getTopics() {
    return topics;
  }

  public List<ExerciseDTO> getExercises() {
    return exercises;
  }

  public List<MaterialDTO> getMaterials() {
    return materials;
  }
}
