package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSFindIterable;
import com.mongodb.client.gridfs.model.GridFSFile;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("File Service Tests")
@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private GridFSBucket gridFSBucket;

    @Mock
    private HttpServletResponse response;

    @Mock
    private GridFSFile gridFSFile;

    @Mock
    private ServletOutputStream outputStream;

    @Mock
    private GridFSFindIterable gridFSFindIterable;

    @InjectMocks
    private FileService fileService;

    private final String fileId = "507f1f77bcf86cd799439011";
    private final String filename = "test.pdf";

    @Test
    @DisplayName("Should stream PDF file successfully")
    void streamPdfFile_shouldStreamSuccessfully() throws IOException {
        // Given
        ObjectId objectId = new ObjectId(fileId);
        when(response.getOutputStream()).thenReturn(outputStream);
        when(gridFSBucket.find(any(Document.class))).thenReturn(gridFSFindIterable);
        when(gridFSFindIterable.first()).thenReturn(gridFSFile);
        when(gridFSFile.getObjectId()).thenReturn(objectId);
        when(gridFSFile.getFilename()).thenReturn(filename);

        // When
        fileService.streamPdfFile(fileId, response);

        // Then
        verify(response).setContentType("application/pdf");
        verify(response).setHeader("Content-Disposition", "inline; filename=\"" + filename + "\"");
        verify(gridFSBucket).downloadToStream(objectId, outputStream);
    }

    @Test
    @DisplayName("Should throw exception when file not found")
    void streamPdfFile_shouldThrowExceptionWhenFileNotFound() {
        // Given
        when(gridFSBucket.find(any(Document.class))).thenReturn(gridFSFindIterable);
        when(gridFSFindIterable.first()).thenReturn(null);

        // When/Then
        assertThrows(IllegalArgumentException.class, () -> fileService.streamPdfFile(fileId, response));
        verify(response, never()).setContentType(anyString());
        verify(response, never()).setHeader(anyString(), anyString());
    }
}