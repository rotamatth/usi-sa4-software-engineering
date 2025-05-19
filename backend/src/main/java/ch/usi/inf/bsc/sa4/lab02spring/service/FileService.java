package ch.usi.inf.bsc.sa4.lab02spring.service;

import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** A service class to support streaming of saved files */
@Service
public class FileService {

  /** GridFSBucket */
  @Autowired private GridFSBucket gridFSBucket;

  /**
   * Streams a file based on it's fileId saved in the database.
   *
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

  /**
   * Stores an image file and returns its URI for use in HTML.
   *
   * @param file The image file to store
   * @return String URI of the stored file
   * @throws IOException if there's an error handling the file
   */
  public String storeImage(MultipartFile file) throws IOException {
    ObjectId fileId =
        gridFSBucket.uploadFromStream(file.getOriginalFilename(), file.getInputStream());
    return "/images/" + fileId.toString();
  }

  /**
   * Streams an image file based on its fileId saved in the database.
   *
   * @param fileId ID of the image file to stream
   * @param response HTTP response to write the image to
   * @throws IOException if there's an error streaming the file
   */
  public void streamImageFile(String fileId, HttpServletResponse response) throws IOException {
    final GridFSFile gridFSFile =
        gridFSBucket.find(new org.bson.Document("_id", new ObjectId(fileId))).first();

    if (gridFSFile == null) {
      throw new IllegalArgumentException("File not found");
    }

    response.setContentType("image/jpeg");
    response.setHeader(
        "Content-Disposition", "inline; filename=\"" + gridFSFile.getFilename() + "\"");

    gridFSBucket.downloadToStream(gridFSFile.getObjectId(), response.getOutputStream());
  }
}
