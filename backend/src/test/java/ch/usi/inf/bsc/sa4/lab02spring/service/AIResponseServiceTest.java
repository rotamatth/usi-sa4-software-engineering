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
import java.util.List;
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

  @Test
  @DisplayName("likeResponse adds like and persists it")
  void likeResponse_addsLikeAndPersists() {
    // Given
    AIResponse response = new AIResponse("Test response");
    when(aiResponseRepository.findById("resp1")).thenReturn(Optional.of(response));
    when(aiResponseRepository.save(any(AIResponse.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // When
    Optional<AIResponse> result = aiResponseService.likeResponse("resp1", "user123");

    // Then
    assertTrue(result.isPresent());
    assertEquals(1, result.get().getRating().getLikes());
    assertEquals(0, result.get().getRating().getDislikes());
    verify(aiResponseRepository).save(response);
  }

  @Test
  @DisplayName("dislikeResponse adds dislike and persists it")
  void dislikeResponse_addsDislikeAndPersists() {
    // Given
    AIResponse response = new AIResponse("Test response");
    when(aiResponseRepository.findById("resp2")).thenReturn(Optional.of(response));
    when(aiResponseRepository.save(any(AIResponse.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // When
    Optional<AIResponse> result = aiResponseService.dislikeResponse("resp2", "user456");

    // Then
    assertTrue(result.isPresent());
    assertEquals(0, result.get().getRating().getLikes());
    assertEquals(1, result.get().getRating().getDislikes());
    verify(aiResponseRepository).save(response);
  }

  @Test
  @DisplayName("Repeated like and dislike do not increment counts")
  void repeatedLikeAndDislike_doNotIncrementCounts() {
    // Given
    AIResponse response = new AIResponse("Test response");
    when(aiResponseRepository.findById("resp1")).thenReturn(Optional.of(response));
    when(aiResponseRepository.save(any(AIResponse.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // When
    aiResponseService.likeResponse("resp1", "user123");
    aiResponseService.likeResponse("resp1", "user123"); // Repeated like
    aiResponseService.dislikeResponse("resp1", "user123");
    aiResponseService.dislikeResponse("resp1", "user123"); // Repeated dislike

    // Then
    assertEquals(0, response.getRating().getLikes());
    assertEquals(1, response.getRating().getDislikes());
    verify(aiResponseRepository, times(4)).save(response);
  }

  @Test
  @DisplayName("likeResponse returns empty when response not found")
  void likeResponse_returnsEmptyIfResponseNotFound() {
    // Given
    when(aiResponseRepository.findById("invalid")).thenReturn(Optional.empty());

    // When
    Optional<AIResponse> result = aiResponseService.likeResponse("invalid", "user789");

    // Then
    assertTrue(result.isEmpty());
    verify(aiResponseRepository, never()).save(any());
  }

  @Test
  @DisplayName("dislikeResponse returns empty when response not found")
  void dislikeResponse_returnsEmptyIfResponseNotFound() {
    // Given
    when(aiResponseRepository.findById("invalid")).thenReturn(Optional.empty());

    // When
    Optional<AIResponse> result = aiResponseService.dislikeResponse("invalid", "user789");

    // Then
    assertTrue(result.isEmpty());
    verify(aiResponseRepository, never()).save(any());
  }

  @Test
  @DisplayName("getAllPublicResponsesFromAFile returns matching AIFileResponses")
  void getAllPublicResponsesFromFile_returnsExpectedList() {
    // Given
    List<AIFileResponse> responses =
        List.of(
            new AIFileResponse("response1", "file123", "prompt", "selected text", "owner123"),
            new AIFileResponse("response2", "file123", "prompt", "selected text", "owner123"));

    when(aiResponseRepository.findByFileIdAndPublished("file123")).thenReturn(responses);

    // When
    List<AIFileResponse> result = aiResponseService.getAllPublicResponsesFromAFile("file123");

    // Then
    assertEquals(2, result.size());
    assertEquals("response1", result.get(0).getResponse());
    assertEquals("response2", result.get(1).getResponse());
  }
}
