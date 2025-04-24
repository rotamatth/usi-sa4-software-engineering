package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.URLMaterialDTO;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

/** Represents a Material that contains URL content */
@TypeAlias("urlMaterial")
@Document(collection = "materials")
public class URLMaterial extends AbstractMaterial {
  /** The link stored in the material */
  private final String url;

  /**
   * Persistence Constructor of the URLMaterial based on params
   *
   * @param id
   * @param title
   * @param description
   * @param url
   */
  @PersistenceCreator
  public URLMaterial(String id, String title, String description, String url) {
    super(id, title, description);
    this.url = url;
  }

  /**
   * Constructor based on params without id.
   *
   * @param title
   * @param description
   * @param url
   */
  public URLMaterial(String title, String description, String url) {
    super(title, description);
    this.url = url;
  }

  /**
   * Returns the content type of itself
   *
   * @return contentType String
   */
  @Override
  public String getContentType() {
    return "url";
  }

  /**
   * Convert this material to main Material DTO
   *
   * @return MaterialDTO
   */
  @Override
  public MaterialDTO toDto() {
    return new URLMaterialDTO(getId(), getTitle(), getDescription(), getUrl());
  }

  /** Throws because there is no file to be deleted here */
  @Override
  public void deleteFile(GridFsTemplate gridFsTemplate) {
    throw new UnsupportedOperationException("This material does not have a file to be deleted");
  }

  /**
   * Getter for the url. Currently, not in use.
   *
   * @return url of the URLMaterial
   */
  public String getUrl() {
    return url;
  }
}
