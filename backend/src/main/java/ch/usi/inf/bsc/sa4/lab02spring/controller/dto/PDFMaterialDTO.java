package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/** DTO for transferring PDF learning material */
public class PDFMaterialDTO extends MaterialDTO {
  /** ID of the file in the storage system */
  private final String fileId;

  /** Original filename of the file in the storage system */
  private final String originalFilename;

  /** Size of the file in bytes */
  private final long fileSize;

  /**
   * Constructor for creating a PDFMaterialDTO.
   *
   * @param id ID of the material
   * @param title Title of the material
   * @param description Description of the material
   * @param fileId ID of the file in the storage system
   * @param originalFilename Original filename of the file in the storage system
   * @param fileSize Size of the file in bytes
   */
  public PDFMaterialDTO(
      String id,
      String title,
      String description,
      String fileId,
      String originalFilename,
      long fileSize) {
    super(id, title, description, "picture_as_pdf", "pdf");
    this.fileId = fileId;
    this.originalFilename = originalFilename;
    this.fileSize = fileSize;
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

  /**
   * Gets the size of the file in bytes.
   *
   * @return Size of the file in bytes
   */
  public long getFileSize() {
    return fileSize;
  }
}
