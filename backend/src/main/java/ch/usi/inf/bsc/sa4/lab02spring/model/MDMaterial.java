package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@TypeAlias("mdMaterial")
@Document(collection = "materials")
public class MDMaterial extends Material {
    private final String fileId;
    private final String originalFilename;

    @PersistenceCreator
    public MDMaterial(String id, String title, String description,
                      String fileId, String originalFilename) {
        super(id, title, description, "text_snippet");
        this.fileId = fileId;
        this.originalFilename = originalFilename;
    }

    public MDMaterial(String title, String description, String fileId, String originalFilename) {
        super(title, description, "text_snippet");
        this.fileId = fileId;
        this.originalFilename = originalFilename;
    }

    @Override
    public String getContentForDisplay() {
        return fileId; // Or could return download URL
    }

    @Override
    public String getContentType() {
        return "md";
    }

    @Override
    public String getPreviewText() {
        return "Markdown: " + originalFilename;
    }

//    TODO: Fix this
//    Markdown-specific methods
//    public boolean containsCodeBlocks() {
//        return firstFewLines.contains("```");
//    }

    public String getFileId() {
        return fileId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }
}
