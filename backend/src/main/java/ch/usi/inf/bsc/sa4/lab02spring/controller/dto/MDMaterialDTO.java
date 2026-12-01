package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/** DTO for transferring Markdown material details. */
public class MDMaterialDTO extends MaterialDTO {
  /** ID of the file in the storage system. */
  private final String fileId;

  /** Original filename of the file in the storage system. */
  private final String originalFilename;

  /**
   * Constructs a MDMaterialDTO from a Material entity params.
   *
   * @param id ID of the material
   * @param title Title of the material
   * @param description Description of the material
   * @param fileId ID of the file in the storage system
   * @param originalFilename Original filename of the file in the storage system
   */
  public MDMaterialDTO(
      String id, String title, String description, String fileId, String originalFilename) {
    super(id, title, description, "text_snippet", "md");
    this.fileId = fileId;
    this.originalFilename = originalFilename;
  }

  /**
   * Gets the ID of the file in the storage system.
   *
   * @return ID of the file in the storage system
   */
  public String getFileId() {
    return fileId;
  }

  /**
   * Gets the original filename of the file in the storage system.
   *
   * @return Original filename of the file in the storage system
   */
  public String getOriginalFilename() {
    return originalFilename;
  }
}
