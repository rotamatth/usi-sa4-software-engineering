package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.springframework.web.multipart.MultipartFile;
/**
 * DTO for creating new learning material.
 *
 * @param title the title of the material
 * @param description a brief summary or description of the material
 * @param content the full content or body of the material
 */

public class CreateMaterialDTO {

    public String title;
    public String description;
    public String content; // Deprecated
    public String url;
    public MultipartFile file;

    public CreateMaterialDTO(String title, String description, String content, String url, MultipartFile file) {
        this.title = title;
        this.description = description;
        this.content = content;
        this.url = url;
        this.file = file;
    }

    // === Getters ===

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getContent() {
        return content;
    }

    public String getUrl() {
        return url;
    }

    public MultipartFile getFile() {
        return file;
    }

    // === Validation ===

    public boolean isValid() {
        int count = 0;
        if (file != null && !file.isEmpty()) count++;
        if (url != null && !url.isBlank()) count++;
        return count == 1;
    }
}