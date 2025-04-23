package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a PDF learning material resource. Inherits title and description from {@link Item}.
 */
@TypeAlias("pdfMaterial")
@Document(collection = "materials")
public class PDFMaterial extends Material {
  /** Size of KB for calculations */
  private static final long KBSIZE = 1024L;

  /** Id of the saved PDF in the DB */
  private final String fileId;

  /** Original filename of the PDF */
  private final String originalFilename;

  /** Size of the PDF file in bytes */
  private final long fileSize;

  /**
   * Constructor used by MongoDB when loading persisted materials.
   *
   * @param id the unique identifier of the material
   * @param title the title of the material
   * @param description the description of the material
   * @param fileId the id of the file in the database
   * @param originalFilename the original filename of the file
   * @param fileSize the size of the file in bytes
   */
  @PersistenceCreator
  public PDFMaterial(
      String id,
      String title,
      String description,
      String fileId,
      String originalFilename,
      long fileSize) {
    super(id, title, description);
    this.fileId = fileId;
    this.originalFilename = originalFilename;
    this.fileSize = fileSize;
  }

  /**
   * Constructor for creating a new material (without a known ID).
   *
   * @param title the title of the material
   * @param description the description of the material
   * @param fileId the id of the file in the database
   * @param originalFilename the original filename of the file
   * @param fileSize the size of the file in bytes
   */
  public PDFMaterial(
      String title, String description, String fileId, String originalFilename, long fileSize) {
    super(title, description);
    this.fileId = fileId;
    this.originalFilename = originalFilename;
    this.fileSize = fileSize;
  }

  /**
   * Returns a string representation of the file size in a human-readable format.
   *
   * @return the file size as a string
   */
  private String formatFileSize(long size) {
    if (size < KBSIZE) {
      return size + " B";
    } else if (size < KBSIZE * KBSIZE) {
      return (size / KBSIZE) + " KB";
    } else {
      return (size / (KBSIZE * KBSIZE)) + " MB";
    }
  }

  /**
   * Returns the fileId.
   *
   * @return the fileId
   */
  public String getFileId() {
    return fileId;
  }

  /**
   * Returns the original filename.
   *
   * @return the original filename
   */
  public String getOriginalFilename() {
    return originalFilename;
  }

  /**
   * Returns the file size.
   *
   * @return the file size as a string
   */
  public long getFileSize() {
    return fileSize;
  }
}
