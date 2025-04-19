package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.springframework.web.multipart.MultipartFile;

/**
 * DTO for updating existing learning material.
 *
 * @param title the updated title of the material
 * @param description the updated description of the material
 * @param content the updated content/body of the material
 */
public class UpdateMaterialDTO {

    private String title;
    private String description;
    private String url;
    private MultipartFile file;

    // Getters and setters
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
