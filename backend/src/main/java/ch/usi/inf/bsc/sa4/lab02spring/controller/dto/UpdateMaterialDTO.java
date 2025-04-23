package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.springframework.web.multipart.MultipartFile;

/**
 * DTO (Data Transfer Object) for updating existing learning material.
 * This class encapsulates the new data for a learning material item
 * that is to be updated, such as its title, description, URL, or an attached file.
 */
public class UpdateMaterialDTO {

  /** New title for the material */
  private String title;

  /** New description for the material */
  private String description;

  /** New URL for the material */
  private String url;

  /** New file for the material */
  private MultipartFile file;

  /**
   * Constructs a new UpdateMaterialDTO with the provided values.
   *
   * @param title       the new title for the material
   * @param description the new description for the material
   * @param url         the new URL pointing to the material
   * @param file        the new file associated with the material
   */
  public UpdateMaterialDTO(String title, String description, String url, MultipartFile file) {
    this.title = title;
    this.description = description;
    this.url = url;
    this.file = file;
  }

  /**
   * Returns the title of the material.
   *
   * @return the new title of the material
   */
  public String getTitle() {
    return title;
  }

  /**
   * Sets a new title for the material.
   *
   * @param title the new title to set
   */
  public void setTitle(String title) {
    this.title = title;
  }

  /**
   * Returns the description of the material.
   *
   * @return the new description of the material
   */
  public String getDescription() {
    return description;
  }

  /**
   * Sets a new description for the material.
   *
   * @param description the new description to set
   */
  public void setDescription(String description) {
    this.description = description;
  }

  /**
   * Returns the URL of the material.
   *
   * @return the new URL of the material
   */
  public String getUrl() {
    return url;
  }

  /**
   * Sets a new URL for the material.
   *
   * @param url the new URL to set
   */
  public void setUrl(String url) {
    this.url = url;
  }

  /**
   * Returns the file associated with the material.
   *
   * @return the new file of the material
   */
  public MultipartFile getFile() {
    return file;
  }

  /**
   * Sets a new file for the material.
   *
   * @param file the new file to set
   */
  public void setFile(MultipartFile file) {
    this.file = file;
  }
}

