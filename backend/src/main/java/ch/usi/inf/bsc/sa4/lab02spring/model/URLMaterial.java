package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@TypeAlias("urlMaterial")
@Document(collection = "materials")
public class URLMaterial extends Material {
  private final String url;

  @PersistenceCreator
  public URLMaterial(String id, String title, String description, String url) {
    super(id, title, description);
    this.url = url;
  }

  public URLMaterial(String title, String description, String url) {
    super(title, description);
    this.url = url;
  }

  public String getUrl() {
    return url;
  }
}
