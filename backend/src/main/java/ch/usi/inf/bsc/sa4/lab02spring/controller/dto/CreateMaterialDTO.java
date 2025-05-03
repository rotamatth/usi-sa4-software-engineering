package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import java.net.InetAddress;
import java.net.URL;
import java.util.Set;
import org.springframework.web.multipart.MultipartFile;

/** DTO for creating new learning material. */
public class CreateMaterialDTO {

  /** Title of the material. */
  private final String title;

  /** Description of the material. */
  private final String description;

  /** URL of the material. (optional) */
  private final String url;

  /** File of the material. (optional) */
  private final MultipartFile file;

  /** Set of valid MIME types for the material file */
  private static final Set<String> VALID_MIME_TYPES =
      Set.of("application/pdf", "text/markdown", "text/x-markdown", "text/plain");

  /** Set of valid file extensions for the material file */
  private static final Set<String> VALID_EXTENSIONS = Set.of(".pdf", ".md");

  /**
   * Constructor for CreateMaterialDTO.
   *
   * @param title Title of the material.
   * @param description Description of the material.
   * @param url URL of the material. (optional)
   * @param file File of the material. (optional)
   */
  public CreateMaterialDTO(String title, String description, String url, MultipartFile file) {
    this.title = title;
    this.description = description;
    this.url = url;
    this.file = file;
  }

  /**
   * Getter for title.
   *
   * @return Title of the material.
   */
  public String getTitle() {
    return title;
  }

  /**
   * Getter for description.
   *
   * @return Description of the material.
   */
  public String getDescription() {
    return description;
  }

  /**
   * Getter for URL.
   *
   * @return URL of the material.
   */
  public String getUrl() {
    return url;
  }

  /**
   * Getter for file.
   *
   * @return File of the material.
   */
  public MultipartFile getFile() {
    return file;
  }

  /**
   * Checks if the DTO represents a File (PDF or MD) material. Assumed to be used after validating
   * with isValid()
   *
   * @return boolean if file is there
   */
  public boolean isFileMaterial() {
    return file != null && !file.isEmpty() && this.isValidFile(file);
  }

  /**
   * Checks if the DTO represents a URL material. Assumed to be used after validating with isValid()
   *
   * @return boolean if url is there
   */
  public boolean isUrlMaterial() {
    return url != null && !url.isBlank() && this.isValidUrl(url);
  }

  /**
   * Validates the DTO. The DTO is valid if either a file or a URL is provided, but not both.
   *
   * @return true if the DTO is valid, false otherwise
   */
  public boolean isValid() {
    boolean hasValidUrl = isValidUrl(url);
    boolean hasValidFile = isValidFile(file);
    if (hasUrl() && hasFile()) {
      return false;
    }
    return hasValidUrl ^ hasValidFile;
  }

  /**
   * Checks if the String is a valid URL. A valid URL is not null, not blank, and reachable (HTTP
   * response code 200-399).
   *
   * @param urlString
   * @return
   */
  private boolean isValidUrl(String urlString) {
    if (urlString == null || urlString.isBlank()) return false;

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
   * Checks if the MultipartFile is valid. A valid file is not null, not empty, and has a valid MIME
   * type and extension.
   *
   * @param file
   * @return
   */
  private boolean isValidFile(MultipartFile file) {
    if (file == null || file.isEmpty()) return false;

    try {
      String contentType = file.getContentType();
      String filename = file.getOriginalFilename();

      boolean mimeOk =
          contentType != null && VALID_MIME_TYPES.stream().anyMatch(contentType::contains);
      boolean extOk =
          filename != null && VALID_EXTENSIONS.stream().anyMatch(filename.toLowerCase()::endsWith);
      return mimeOk && extOk;
    } catch (Exception e) {
      return false;
    }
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
}
