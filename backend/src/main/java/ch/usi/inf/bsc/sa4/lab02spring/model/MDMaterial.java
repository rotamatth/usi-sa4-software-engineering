package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@TypeAlias("mdMaterial")
@Document(collection = "materials")
public class MDMaterial extends Material {
  private final String fileId;
  private final String originalFilename;

  @PersistenceCreator
  public MDMaterial(
      String id, String title, String description, String fileId, String originalFilename) {
    super(id, title, description);
    this.fileId = fileId;
    this.originalFilename = originalFilename;
  }

  public MDMaterial(String title, String description, String fileId, String originalFilename) {
    super(title, description);
    this.fileId = fileId;
    this.originalFilename = originalFilename;
  }

  public String getFileId() {
    return fileId;
  }

  public String getOriginalFilename() {
    return originalFilename;
  }
}
