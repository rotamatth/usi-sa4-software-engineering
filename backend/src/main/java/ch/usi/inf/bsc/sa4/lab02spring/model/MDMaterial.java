package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MDMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

/**
 * Represents a Markdown learning material resource. Inherits title and description from {@link
 * Item}.
 */
@TypeAlias("mdMaterial")
@Document(collection = "materials")
public class MDMaterial extends AbstractMaterial {

  /** Id of the file saved in the DB */
  private final String fileId;

  /** Original filename of the file saved in the DB */
  private final String originalFilename;

  /**
   * Constructor used by MongoDB when loading persisted materials.
   *
   * @param id the unique identifier of the material
   * @param title the title of the material
   * @param description the description of the material
   * @param fileId the id of the file saved in the DB
   * @param originalFilename the original filename of the file saved in the DB
   */
  @PersistenceCreator
  public MDMaterial(
      String id, String title, String description, String fileId, String originalFilename) {
    super(id, title, description);
    this.fileId = fileId;
    this.originalFilename = originalFilename;
  }

  /**
   * Constructor for creating a new material (without a known ID).
   *
   * @param title the title of the material
   * @param description the description of the material
   * @param fileId the id of the file saved in the DB
   * @param originalFilename the original filename of the file saved in the DB
   */
  public MDMaterial(String title, String description, String fileId, String originalFilename) {
    super(title, description);
    this.fileId = fileId;
    this.originalFilename = originalFilename;
  }

  /**
   * Returns the content type of itself
   *
   * @return contentType String
   */
  @Override
  public String getContentType() {
    return "md";
  }

  /**
   * Convert this material to main Material DTO
   *
   * @return MaterialDTO
   */
  @Override
  public MaterialDTO toDto() {
    return new MDMaterialDTO(
        getId(), getTitle(), getDescription(), getFileId(), getOriginalFilename());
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
   * Getter for the fileId.
   *
   * @return the fileId
   */
  public String getFileId() {
    return fileId;
  }

  /**
   * Getter for the originalFilename.
   *
   * @return the originalFilename
   */
  public String getOriginalFilename() {
    return originalFilename;
  }
}
