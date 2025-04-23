package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public class PDFMaterialDTO extends MaterialDTO {
  private final String fileId;
  private final String originalFilename;
  private final long fileSize;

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

  public String getFileId() {
    return fileId;
  }

  public String getOriginalFilename() {
    return originalFilename;
  }

  public long getFileSize() {
    return fileSize;
  }
}
