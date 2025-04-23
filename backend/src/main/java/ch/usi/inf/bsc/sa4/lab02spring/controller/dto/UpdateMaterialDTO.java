package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.springframework.web.multipart.MultipartFile;


/**
 * DTO for updating existing learning material.
 */
public class UpdateMaterialDTO {

  private String title;
  private String description;
  private String url;
  private MultipartFile file;

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public MultipartFile getFile() {
    return file;
  }

  public void setFile(MultipartFile file) {
    this.file = file;
  }
}
