package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import static ch.usi.inf.bsc.sa4.lab02spring.utils.UrlValidator.isValidUrl;

import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

/** DTO for creating new learning material. */
public class CreateMaterialDTO {

  /** Set of valid MIME types for the material file */
  private static final Set<String> VALID_MIME_TYPES =
      Set.of("application/pdf", "text/markdown", "text/x-markdown", "text/plain");

  /** Set of valid file extensions for the material file */
  private static final Set<String> VALID_EXTENSIONS = Set.of(".pdf", ".md");

  /** Logger for logging messages and errors. */
  private static final Logger LOGGER = LoggerFactory.getLogger(CreateMaterialDTO.class);

  /** Title of the material. */
  private final String title;

  /** Description of the material. */
  private final String description;

  /** URL of the material. (optional) */
  private final String url;

  /** File of the material. (optional) */
  private final MultipartFile file;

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
    return url != null && !url.isBlank() && isValidUrl(url);
  }

  /**
   * Validates the DTO. The DTO is valid if either a file or a URL is provided, but not both.
   *
   * @return true if the DTO is valid, false otherwise
   */
  public boolean isValid() {
    if (hasUrl() && hasFile()) {
      LOGGER.error("Both URL and file provided. Only one is allowed.");
      return false;
    }

    final boolean hasValidUrl = hasUrl() && isValidUrl(url);
    final boolean hasValidFile = isValidFile(file);

    if (!hasValidUrl && !hasValidFile) {
      LOGGER.error("Neither URL nor file provided. One is required.");
      return false;
    }

    return hasValidUrl ^ hasValidFile;
  }

  /**
   * Checks if the MultipartFile is valid. A valid file is not null, not empty, and has a valid MIME
   * type and extension.
   *
   * @param file the MultipartFile to check
   * @return true if the file is valid, false otherwise
   */
  private boolean isValidFile(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      return false;
    }
    try {
      final String contentType = file.getContentType();
      final String filename = file.getOriginalFilename();

      final boolean mimeOk =
          contentType != null && VALID_MIME_TYPES.stream().anyMatch(contentType::contains);
      final boolean extOk =
          filename != null
              && VALID_EXTENSIONS.stream()
                  .anyMatch(ext -> filename.toLowerCase(Locale.ROOT).endsWith(ext));

      return mimeOk && extOk;
    } catch (Exception e) {
      LOGGER.error(e.getMessage(), e);
      return false;
    }
  }

  /**
   * Checks if the URL is not null and not blank.
   *
   * @return true if the URL is not null and not blank, false otherwise
   */
  private boolean hasUrl() {
    return url != null && !url.isBlank() && !"null".equals(url);
  }

  /**
   * Checks if the file is not null and not empty.
   *
   * @return true if the file is not null and not empty, false otherwise
   */
  private boolean hasFile() {
    return file != null && !file.isEmpty();
  }
}
