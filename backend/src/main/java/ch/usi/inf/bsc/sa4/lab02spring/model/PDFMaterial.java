package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@TypeAlias("pdfMaterial")
@Document(collection = "materials")
public class PDFMaterial extends Material {
    private final String fileId;
    private final String originalFilename;
    private final long fileSize;

    @PersistenceCreator
    public PDFMaterial(String id, String title, String description,
                       String fileId, String originalFilename, long fileSize) {
        super(id, title, description, "picture_as_pdf");
        this.fileId = fileId;
        this.originalFilename = originalFilename;
        this.fileSize = fileSize;
    }

    public PDFMaterial(String title, String description, String fileId, String originalFilename, long fileSize) {
        super(title, description, "picture_as_pdf");
        this.fileId = fileId;
        this.originalFilename = originalFilename;
        this.fileSize = fileSize;
    }

    @Override
    public String getContentForDisplay() {
        return fileId; // Or could return download URL
    }

    @Override
    public String getContentType() {
        return "pdf";
    }

    @Override
    public String getPreviewText() {
        return "PDF: " + originalFilename + " (" + formatFileSize(fileSize) + ")";
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        return (size / 1024) + " KB";
    }

    // PDF-specific methods
    public String getFileExtension() {
        return originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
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
}