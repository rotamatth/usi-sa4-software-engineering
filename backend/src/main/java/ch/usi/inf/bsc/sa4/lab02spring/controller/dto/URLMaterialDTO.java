package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public class URLMaterialDTO extends MaterialDTO {
  private final String url;

  public URLMaterialDTO(String id, String title, String description, String url) {
    super(id, title, description, "link", "url");
    this.url = url;
  }

  public String getUrl() {
    return url;
  }
}
