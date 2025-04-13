package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
/**
 * Represents a learning material resource that contains a body of content.
 * Inherits title and description from {@link Item}.
 */
@Document(collection = "materials")
public class Material extends Item {

  /**
   * The main body/content of the material.
   * This could be plain text, HTML, markdown, etc.
   */
  private String content;

  /**
   * Constructor used by MongoDB when loading persisted materials.
   *
   * @param id          the unique identifier of the material
   * @param title       the title of the material
   * @param description the description of the material
   * @param content     the actual content of the material
   */
  @PersistenceConstructor
  public Material(String id, String title, String description, String content) {
    super(id, title, description, "");
    this.content = content;
  }

  /**
   * Constructor for creating a new material (without a known ID).
   *
   * @param title       the title of the material
   * @param description the description of the material
   * @param content     the actual content of the material
   */
  public Material(String title, String description, String content) {
    super(title, description, "");
    this.content = content;
  }

  /**
   * Returns the main content of the material.
   *
   * @return content string
   */
  public String getContent() {
    return content;
  }

  /**
   * Sets the content of the material.
   *
   * @param content the new content
   */
  public void setContent(String content) {
    this.content = content;
  }
}