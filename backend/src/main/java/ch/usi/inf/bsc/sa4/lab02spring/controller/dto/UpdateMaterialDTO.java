package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.net.InetAddress;
import java.net.URL;
import java.util.Set;
import org.springframework.web.multipart.MultipartFile;

/**
 * DTO (Data Transfer Object) for updating existing learning material. This class encapsulates the
 * new data for a learning material item that is to be updated, such as its title, description, URL,
 * or an attached file.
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

  /** Set of valid MIME types for the material file */
  private static final Set<String> VALID_MIME_TYPES =
      Set.of("application/pdf", "text/markdown", "text/x-markdown", "text/plain");

  /** Set of valid file extensions for the material file */
  private static final Set<String> VALID_EXTENSIONS = Set.of(".pdf", ".md");

  /**
   * Constructs a new UpdateMaterialDTO with the provided values.
   *
   * @param title the new title for the material
   * @param description the new description for the material
   * @param url the new URL pointing to the material
   * @param file the new file associated with the material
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

  /**
   * Returns true if the DTO is valid for update: - At most one of file or URL is provided. - If one
   * is provided, it must be valid.
   */
  public boolean isValid() {
    final boolean hasFile = hasFile();
    final boolean hasUrl = hasUrl();

    if (hasFile && hasUrl) {
      return false;
    }

    return (!hasFile || isValidFile(file)) && (!hasUrl || isValidUrl(url));
  }

  /**
   * Checks if the URL is not null and not blank.
   *
   * @return
   */
  private boolean hasUrl() {
    return url != null && !url.isBlank();
  }

  /**
   * Checks if the file is not null and not empty.
   *
   * @return
   */
  private boolean hasFile() {
    return file != null && !file.isEmpty();
  }

  /**
   * Checks if the DTO has a valid File. A valid file is one that is not null, not empty, and has a
   * valid
   *
   * @return true if the file is valid, false otherwise
   */
  public boolean hasValidFile() {
    return hasFile() && isValidFile(file);
  }

  /**
   * Checks if the DTO has a valid URL. A valid URL is one that is not null, not blank, and
   * reachable
   *
   * @return
   */
  public boolean hasValidUrl() {
    return hasUrl() && isValidUrl(url);
  }

  /**
   * Validates the URL by checking if it is reachable.
   *
   * @param urlString
   * @return
   */
  private boolean isValidUrl(String urlString) {
    try {
      URL url = new URL(urlString);

      String protocol = url.getProtocol().toLowerCase();
      if (!protocol.equals("http") && !protocol.equals("https")) {
        return false;
      }

      String host = url.getHost();
      if (host.equals("localhost")
          || host.equals("127.0.0.1")
          || host.equals("::1")
          || host.endsWith(".local")) {
        return false;
      }

      InetAddress address = InetAddress.getByName(host);
      if (address.isSiteLocalAddress()
          || address.isLoopbackAddress()
          || address.isAnyLocalAddress()) {
        return false;
      }

      return true;

    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Validates the file by checking its MIME type and extension.
   *
   * @param file
   * @return
   */
  private boolean isValidFile(MultipartFile file) {
    final String contentType = file.getContentType();
    final String filename = file.getOriginalFilename();

    final boolean mimeOk =
        contentType != null && VALID_MIME_TYPES.stream().anyMatch(contentType::contains);
    final boolean extOk =
        filename != null && VALID_EXTENSIONS.stream().anyMatch(filename.toLowerCase()::endsWith);

    return mimeOk && extOk;
  }
}
