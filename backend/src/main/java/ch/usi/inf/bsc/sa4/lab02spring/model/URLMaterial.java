package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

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
   * Getter for the url. Currently, not in use.
   *
   * @return url of the URLMaterial
   */
  public String getUrl() {
    return url;
  }
}
