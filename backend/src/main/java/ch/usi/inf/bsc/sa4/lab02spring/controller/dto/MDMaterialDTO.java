package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public class MDMaterialDTO extends MaterialDTO {
    private String fileId;
    private String originalFilename;

    public MDMaterialDTO() {
        super();
        this.setContentType("md");
    }

    private void setContentType(String md) {
    }

    public MDMaterialDTO(String id, String title, String description,
                         String fileId, String originalFilename) {
        super(id, title, description, "text_snippet", "md");
        this.fileId = fileId;
        this.originalFilename = originalFilename;
    }

    public String getFileId() {
        return fileId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }
}
