package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.PDFMaterialDTO;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

/**
 * Represents a PDF learning material resource. Inherits title and description from {@link Item}.
 */
@TypeAlias("pdfMaterial")
@Document(collection = "materials")
public class PDFMaterial extends AbstractMaterial {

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
   * Returns the content type of itself
   *
   * @return contentType String
   */
  @Override
  public String getContentType() {
    return "pdf";
  }

  /**
   * Convert this material to main Material DTO
   *
   * @return MaterialDTO
   */
  @Override
  public MaterialDTO toDto() {
    return new PDFMaterialDTO(
        getId(), getTitle(), getDescription(), getFileId(), getOriginalFilename(), getFileSize());
  }

  /**
   * Deletes the file from this material
   *
   * @param gridFsTemplate the GridFsTemplate to interact with the database
   */
  @Override
  public void deleteFile(GridFsTemplate gridFsTemplate) {
    gridFsTemplate.delete(new Query(Criteria.where("_id").is(new ObjectId(fileId))));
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
