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

  //  Decided not to use it for now, but leaving it here for later. If spotless/sonarqube won't tell
  // us to delete it of course.
  //  public String getDomain() {
  //    try {
  //      URI uri = new URI(url);
  //      return uri.getHost();
  //    } catch (URISyntaxException e) {
  //      return "";
  //    }
  //  }

  public String getUrl() {
    return url;
  }
}
