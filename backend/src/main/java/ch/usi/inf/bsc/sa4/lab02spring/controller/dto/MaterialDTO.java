package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;

/** DTO for transferring learning material details. contentType can be "url", "md" or "pdf". */
public class MaterialDTO extends ItemDTO {

  /** Content type of the material behind the DTO, either url, md or pdf. */
  private String contentType;

  /**
   * Constructor parent for all types of Material used when getting materials.
   *
   * @param id
   * @param title
   * @param description
   * @param icon
   * @param contentType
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
  public MaterialDTO(Material material) {
    super(material);
    switch (material) {
      case URLMaterial urlMaterial -> this.contentType = "url";
      case PDFMaterial pdfMaterial -> this.contentType = "pdf";
      case MDMaterial mdMaterial -> this.contentType = "md";
      default -> {
        this.contentType = null;
      }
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
