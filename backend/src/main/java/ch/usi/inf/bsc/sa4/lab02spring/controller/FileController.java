package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller used to handle file uploads for materials.
 */
@RestController
public class FileController {
  /**
   * File service for handling the files
   */
  @Autowired private FileService fileService;

  /**
   * Gets a file from its fileId
   * @param fileId
   * @param response
   * @throws IOException
   */
  @GetMapping("/files/{fileId}")
  public void getPdfFile(@PathVariable String fileId, HttpServletResponse response)
      throws IOException {
    fileService.streamPdfFile(fileId, response);
  }
}
