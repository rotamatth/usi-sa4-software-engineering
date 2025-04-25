package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("File Controller Tests")
@ExtendWith(MockitoExtension.class)
class FileControllerTest {

    @Mock
    private FileService fileService;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private FileController fileController;

    @Test
    @DisplayName("Should handle file download request")
    void getPdfFile_shouldHandleDownload() throws IOException {
        // Given
        String fileId = "123";

        // When
        fileController.getPdfFile(fileId, response);

        // Then
        verify(fileService).streamPdfFile(fileId, response);
    }
}