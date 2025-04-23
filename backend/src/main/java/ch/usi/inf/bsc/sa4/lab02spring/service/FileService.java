package ch.usi.inf.bsc.sa4.lab02spring.service;

import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * A service class to support streaming of saved files
 */
@Service
public class FileService {

  /**
   * GridFSBucket
   */
  @Autowired private GridFSBucket gridFSBucket;

  /**
   * Streams a file based on it's fileId saved in the database.
   * @param fileId
   * @param response
   * @throws IOException
   */
  public void streamPdfFile(String fileId, HttpServletResponse response) throws IOException {
    final GridFSFile gridFSFile =
        gridFSBucket.find(new org.bson.Document("_id", new ObjectId(fileId))).first();

    if (gridFSFile == null) {
      throw new IllegalArgumentException("File not found");
    }

    response.setContentType("application/pdf");
    response.setHeader(
        "Content-Disposition", "inline; filename=\"" + gridFSFile.getFilename() + "\"");

    gridFSBucket.downloadToStream(gridFSFile.getObjectId(), response.getOutputStream());
  }
}
