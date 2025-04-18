package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.*;

/**
 * DTO for transferring learning material details.
 *
 * @param id unique identifier of the material
 * @param title title of the material
 * @param description a brief summary or description of the material
 * @param content the full content/body of the material
 */
public class MaterialDTO extends ItemDTO {
  /**
   * Constructs a MaterialDTO from a Material entity.
   *
   * @param material the Material entity to convert into a DTO
   */
  private String contentType; // "url", "pdf", or "md"
  // Constructors
  public MaterialDTO() {
    super();
  }

  public MaterialDTO(String id, String title, String description,
                     String icon, String contentType) {
    super(id, title, description, icon);
    this.contentType = contentType;
  }

  public MaterialDTO(Material material) {
    super(material);
      switch (material) {
          case URLMaterial urlMaterial -> this.contentType = "url";
          case PDFMaterial pdfMaterial -> this.contentType = "pdf";
          case MDMaterial mdMaterial -> this.contentType = "md";
          default -> {
          }
      }
  }

  public String getContentType() {
    return contentType;
  }
}
