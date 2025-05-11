package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AIResponseRepository;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

@DisplayName("AI Response Service Tests")
@ExtendWith(MockitoExtension.class)
class AIResponseServiceTest {

  @InjectMocks private AIResponseService aiResponseService;

  @Mock private AIService aiService;

  @Mock private AIResponseRepository aiResponseRepository;

  @Mock private GridFsTemplate gridFsTemplate;

  @Test
  @DisplayName("createAIResponse saves and returns AIResponse with the correct answer")
  void createAIResponse_savesAndReturnsAIResponse() {
    // Given
    when(aiService.questionAnswer("What is AI?")).thenReturn("Artificial Intelligence");
    when(aiResponseRepository.save(any(AIResponse.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // When
    AIResponse response = aiResponseService.createAIResponse("What is AI?");

    // Then
    assertNotNull(response);
    assertEquals("Artificial Intelligence", response.getResponse());
    verify(aiResponseRepository).save(any(AIResponse.class));
  }

  @Test
  @DisplayName("questionAnswerWithFileContext returns empty when file is not found")
  void questionAnswerWithFileContext_fileNotFound() {
    when(gridFsTemplate.findOne(any(Query.class))).thenReturn(null);

    Optional<AIFileResponse> result =
        aiResponseService.questionAnswerWithFileContext(
            new FileAIPromptDTO("userId", "fileId", "selected text", "What is this?"));

    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("questionAnswerWithFileContext returns empty when file reading fails")
  void questionAnswerWithFileContext_fileReadingFails() throws IOException {
    // Given
    GridFSFile file = mock(GridFSFile.class);
    GridFsResource resource = mock(GridFsResource.class);
    InputStream mockInputStream = mock(InputStream.class);

    when(gridFsTemplate.findOne(any(Query.class))).thenReturn(file);
    when(gridFsTemplate.getResource(file)).thenReturn(resource);
    when(resource.getContent()).thenReturn(mockInputStream);
    when(mockInputStream.readAllBytes()).thenThrow(new IOException());

    // When
    Optional<AIFileResponse> result =
        aiResponseService.questionAnswerWithFileContext(
            new FileAIPromptDTO("userId", "fileId", "selected text", "What is this?"));

    // Then
    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("questionAnswerWithFileContext saves and returns AIFileResponse with correct data")
  void questionAnswerWithFileContext_savesAndReturnsAIFileResponse() throws IOException {
    // Given
    GridFSFile file = mock(GridFSFile.class);
    GridFsResource resource = mock(GridFsResource.class);
    when(gridFsTemplate.findOne(any(Query.class))).thenReturn(file);
    when(gridFsTemplate.getResource(file)).thenReturn(resource);
    when(resource.getContent())
        .thenReturn(new ByteArrayInputStream("File content".getBytes(StandardCharsets.UTF_8)));
    when(aiService.questionAnswer(anyString())).thenReturn("Answer based on file context");
    when(aiResponseRepository.save(any(AIFileResponse.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // When
    FileAIPromptDTO dto = new FileAIPromptDTO("userId", "fileId", "selected text", "What is this?");
    Optional<AIFileResponse> result = aiResponseService.questionAnswerWithFileContext(dto);

    // Then
    assertTrue(result.isPresent());
    AIFileResponse response = result.get();
    assertEquals("Answer based on file context", response.getResponse());
    assertEquals("fileId", response.getFileId());
    assertEquals("What is this?", response.getUserPrompt());
    assertEquals("selected text", response.getSelectedText());
    verify(aiResponseRepository).save(any(AIFileResponse.class));
  }
}
