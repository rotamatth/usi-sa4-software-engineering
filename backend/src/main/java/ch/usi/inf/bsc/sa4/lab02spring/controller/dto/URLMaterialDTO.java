package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO representing URLMaterial
 */
public class URLMaterialDTO extends MaterialDTO {

  /**
   * The link stored in the material
   */
  private final String url;

  /**
   * Constructor from params
   * @param id
   * @param title
   * @param description
   * @param url
   */
  public URLMaterialDTO(String id, String title, String description, String url) {
    super(id, title, description, "link", "url");
    this.url = url;
  }

  /**
   * Getter for the url. Currently, not in use.
   * @return url of the DTO
   */
  public String getUrl() {
    return url;
  }
}
