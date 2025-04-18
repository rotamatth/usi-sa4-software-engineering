package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public class PDFMaterialDTO extends MaterialDTO {
    private String fileId;
    private String originalFilename;
    private long fileSize;

    public PDFMaterialDTO() {
        super();
        this.setContentType("pdf");
    }

    private void setContentType(String pdf) {
    }

    public PDFMaterialDTO(String id, String title, String description,
                          String fileId, String originalFilename,
                          long fileSize) {
        super(id, title, description, "picture_as_pdf", "pdf");
        this.fileId = fileId;
        this.originalFilename = originalFilename;
        this.fileSize = fileSize;
    }

    public String getFileId() {
        return fileId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public long getFileSize() {
        return fileSize;
    }



    // Getters and setters...
}