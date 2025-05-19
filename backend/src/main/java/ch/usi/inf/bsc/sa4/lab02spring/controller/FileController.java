package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** REST controller used to handle file uploads for materials. */
@RestController
public class FileController {
  /** File service for handling the files */
  @Autowired private FileService fileService;

  /**
   * Gets a file from its fileId
   *
   * @param fileId
   * @param response
   * @throws IOException
   */
  @GetMapping("/files/{fileId}")
  public void getPdfFile(@PathVariable String fileId, HttpServletResponse response)
      throws IOException {
    fileService.streamPdfFile(fileId, response);
  }

  @GetMapping("/images/{imageId}")
  public void getImage(@PathVariable String imageId, HttpServletResponse response)
      throws IOException {
    fileService.streamImageFile(imageId, response);
  }

  @PostMapping("/images/storeImage")
  public String storeImage(@RequestParam("image") MultipartFile file) throws IOException {
    return fileService.storeImage(file);
  }
}
