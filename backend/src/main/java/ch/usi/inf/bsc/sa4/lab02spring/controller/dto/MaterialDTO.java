package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;

/** DTO for transferring learning material details. contentType can be "url", "md" or "pdf". */
public class MaterialDTO extends ItemDTO {

  /** Content type of the material behind the DTO, either url, md or pdf. */
  private String contentType;

  /**
   * Constructor parent for all types of Material used when getting materials.
   *
   * @param id the ID of the material
   * @param title the title of the material
   * @param description the description of the material
   * @param icon the icon representing the material
   * @param contentType the content type of the material
   */
  public MaterialDTO(String id, String title, String description, String icon, String contentType) {
    super(id, title, description, icon);
    this.contentType = contentType;
  }

  /**
   * Constructs a MaterialDTO from a Material entity.
   *
   * @param material the Material entity to convert into a DTO
   */
  public MaterialDTO(AbstractMaterial material) {
    super(material);
    if (material instanceof URLMaterial) {
      this.contentType = "url";
    } else if (material instanceof PDFMaterial) {
      this.contentType = "pdf";
    } else if (material instanceof MDMaterial) {
      this.contentType = "md";
    } else {
      throw new IllegalArgumentException(
          "Unknown material type when converting to DTO: " + material.getClass().getName());
    }
  }

  /**
   * Gets the content type of the MaterialDTO. Can be either "url", "md" or "pdf".
   *
   * @return content type of the material represented by the DTO
   */
  public String getContentType() {
    return contentType;
  }
}
