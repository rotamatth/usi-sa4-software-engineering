package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Material;

/**
 * DTO for transferring learning material details.
 *
 * @param id unique identifier of the material
 * @param title title of the material
 * @param description a brief summary or description of the material
 * @param content the full content/body of the material
 */
public record MaterialDTO(
    String id, String title, String description, String content, String icon) {
  /**
   * Constructs a MaterialDTO from a Material entity.
   *
   * @param material the Material entity to convert into a DTO
   */
  public MaterialDTO(Material material) {
    this(
        material.getId(),
        material.getTitle(),
        material.getDescription(),
        material.getContent(),
        material.getIcon());
  }
}
