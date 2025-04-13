package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;
/**
 * DTO for creating new learning material.
 *
 * @param title       the title of the material
 * @param description a brief summary or description of the material
 * @param content     the full content or body of the material
 */
public record CreateMaterialDTO(String title, String description, String content) {}
