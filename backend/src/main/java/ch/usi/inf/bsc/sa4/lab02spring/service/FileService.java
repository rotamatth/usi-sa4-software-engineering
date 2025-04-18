package ch.usi.inf.bsc.sa4.lab02spring.service;

import jakarta.servlet.http.HttpServletResponse; // Use jakarta.servlet for Spring Boot 3+
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.types.ObjectId;

import java.io.IOException;

@Service
public class FileService {

    @Autowired
    private GridFSBucket gridFSBucket;

    public void streamPdfFile(String fileId, HttpServletResponse response) throws IOException {
        GridFSFile gridFSFile = gridFSBucket.find(new org.bson.Document("_id", new ObjectId(fileId))).first();

        if (gridFSFile == null) {
            throw new IllegalArgumentException("File not found");
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=\"" + gridFSFile.getFilename() + "\"");

        gridFSBucket.downloadToStream(gridFSFile.getObjectId(), response.getOutputStream());
    }
}
