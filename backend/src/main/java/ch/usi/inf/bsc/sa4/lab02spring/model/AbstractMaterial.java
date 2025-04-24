package ch.usi.inf.bsc.sa4.lab02spring.model;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

@Document(collection = "materials")
@JsonTypeInfo(use = NAME, include = PROPERTY, property = AbstractMaterial.TYPE_PROPERTY)
@JsonSubTypes({
  @JsonSubTypes.Type(value = PDFMaterial.class, name = AbstractMaterial.TYPE_PDF),
  @JsonSubTypes.Type(value = URLMaterial.class, name = AbstractMaterial.TYPE_URL),
  @JsonSubTypes.Type(value = MDMaterial.class, name = AbstractMaterial.TYPE_MD)
})
/**
 * AbstractMaterial represents a learning material resource that contains a body of content.
 *
 * <p>This class serves as a base class for specific material types such as:
 *
 * <ul>
 *   <li>{@link PDFMaterial} - Represents materials in PDF format.
 *   <li>{@link URLMaterial} - Represents materials accessible via a URL.
 *   <li>{@link MDMaterial} - Represents materials in Markdown format.
 * </ul>
 *
 * <p>Each subclass must implement methods to define its content type, convert itself to a DTO, and
 * handle file deletion if applicable.
 *
 * <p>The class inherits common properties like title and description from the {@link Item} class.
 */
public abstract class AbstractMaterial extends Item {

  /** Encapsulated constants for type names */
  public static final String TYPE_PROPERTY = "type";

  /** PDF type name */
  public static final String TYPE_PDF = "pdf";

  /** URL type name */
  public static final String TYPE_URL = "url";

  /** Markdown type name */
  public static final String TYPE_MD = "md";

  /**
   * Constructor used by MongoDB when loading persisted materials.
   *
   * @param id the unique identifier of the material
   * @param title the title of the material
   * @param description the description of the material
   */
  @PersistenceCreator
  protected AbstractMaterial(String id, String title, String description) {
    super(id, title, description, "icon_placeholder");
  }

  /**
   * Constructor for creating a new material (without a known ID).
   *
   * @param title the title of the material
   * @param description the description of the material
   */
  protected AbstractMaterial(String title, String description) {
    super(title, description, "icon_placeholder");
  }

  /**
   * Returns the content type of the material.
   *
   * @return the content type (e.g., "url", "pdf", "md")
   */
  public abstract String getContentType();

  /**
   * Converts this material to its corresponding DTO.
   *
   * @return the DTO representation of this material
   */
  public abstract MaterialDTO toDto();

  /**
   * Deletes the file associated with this material.
   *
   * @param gridFsTemplate the GridFsTemplate to interact with the database
   */
  public abstract void deleteFile(GridFsTemplate gridFsTemplate);
}
