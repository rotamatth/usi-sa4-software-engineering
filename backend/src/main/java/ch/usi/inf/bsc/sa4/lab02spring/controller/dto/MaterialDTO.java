package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Material;

public record MaterialDTO(
    String id, String title, String description, String icon, String content) {

  public MaterialDTO(Material material) {
    this(
        material.getId(),
        material.getTitle(),
        material.getDescription(),
        "",
        material.getContent());
  }
}
