package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO for updating existing learning material.
 *
 * @param title       the updated title of the material
 * @param description the updated description of the material
 * @param content     the updated content/body of the material
 */
public record UpdateMaterialDTO(String title, String description, String content) {}
