package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.springframework.web.multipart.MultipartFile;

/**
 * DTO for creating new learning material.
 */
public class CreateMaterialDTO {

  /**
   * Title of the material.
   */
  public String title;
  /**
   * Description of the material.
   */
  public String description;
  /**
   * URL of the material. (optional)
   */
  public String url;
  /**
   * File of the material. (optional)
   */
  public MultipartFile file;

  /**
   * Constructor for CreateMaterialDTO.
   *
   * @param title       Title of the material.
   * @param description Description of the material.
   * @param url         URL of the material. (optional)
   * @param file        File of the material. (optional)
   */
  public CreateMaterialDTO(String title, String description, String url, MultipartFile file) {
    this.title = title;
    this.description = description;
    this.url = url;
    this.file = file;
  }

  /**
   * Getter for title.
   * @return Title of the material.
   */
  public String getTitle() {
    return title;
  }

  /**
   * Getter for description.
   * @return Description of the material.
   */
  public String getDescription() {
    return description;
  }

  /**
   * Getter for URL.
   * @return URL of the material.
   */
  public String getUrl() {
    return url;
  }

  /**
   * Getter for file.
   * @return File of the material.
   */
  public MultipartFile getFile() {
    return file;
  }

  /**
   * Validates the DTO. The DTO is valid if either a file or a URL is provided, but not both.
   *
   * @return true if the DTO is valid, false otherwise
   */
  public boolean isValid() {
    int count = 0;
    if (file != null && !file.isEmpty()) {
      count++;
    }
    if (url != null && !url.isBlank()) {
      count++;
    }
    return count == 1;
  }
}
