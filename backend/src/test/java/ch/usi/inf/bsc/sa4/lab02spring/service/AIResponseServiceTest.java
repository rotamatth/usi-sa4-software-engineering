package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AIResponseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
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

  @Mock private AttemptRepository attemptRepo;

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
  void questionAnswerWithFileContext_savesAndReturnsAIFileResponse() {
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
  @DisplayName("thumbsUp adds user to voterIds and increases like count")
  void thumbsUp_addsLikeProperly() {
    AIResponse response = new AIResponse("Great answer!");
    when(aiResponseRepository.findById("resp1")).thenReturn(Optional.of(response));
    when(aiResponseRepository.save(any())).thenReturn(response);

    AIResponse result = aiResponseService.thumbsUp("resp1", "user123");

    assertTrue(result.getVoterIds().contains("user123"));
    verify(aiResponseRepository).save(response);
  }

  @Test
  @DisplayName("thumbsDown adds user to voterIds and increases dislike count")
  void thumbsDown_addsDislikeProperly() {
    AIResponse response = new AIResponse("Needs work.");
    when(aiResponseRepository.findById("resp2")).thenReturn(Optional.of(response));
    when(aiResponseRepository.save(any())).thenReturn(response);

    AIResponse result = aiResponseService.thumbsDown("resp2", "user456");

    assertTrue(result.getVoterIds().contains("user456"));
    verify(aiResponseRepository).save(response);
  }

  @Test
  @DisplayName("thumbsUp throws if response not found")
  void thumbsUp_throwsIfResponseMissing() {
    when(aiResponseRepository.findById("invalid")).thenReturn(Optional.empty());

    assertThrows(
        IllegalArgumentException.class, () -> aiResponseService.thumbsUp("invalid", "user789"));
  }

  @Test
  @DisplayName("getAllPublicResponsesFromAFile returns matching AIFileResponses")
  void getAllPublicResponsesFromFile_returnsExpectedList() {
    List<AIFileResponse> responses =
        List.of(
            new AIFileResponse("file123", "prompt", "response1", "selected text", "owner123"),
            new AIFileResponse("file123", "prompt", "response2", "selected text", "owner123"));

    when(aiResponseRepository.findByFileIdAndPublished("file123")).thenReturn(responses);

    List<AIFileResponse> result = aiResponseService.getAllPublicResponsesFromAFile("file123");

    assertEquals(2, result.size());
  }

  @Test
  @DisplayName("getAllResponsesFromAttemptsOfExercise returns published responses")
  void getAllResponsesFromAttemptsOfExercise_returnsPublishedResponses() {
    // — given —
    // mock an Attempt, stub getId()
    Attempt mockAttempt = mock(Attempt.class);
    when(mockAttempt.getAttemptid()).thenReturn("x1");
    when(attemptRepo.findByExerciseidContaining("e1")).thenReturn(List.of(mockAttempt));

    // mock an AIAttemptResponse list
    AIAttemptResponse mockResp = mock(AIAttemptResponse.class);
    List<AIAttemptResponse> publishedList = List.of(mockResp);
    when(aiResponseRepository.findByAttemptIdInAndPublished(List.of("x1")))
        .thenReturn(publishedList);

    // — when —
    List<AIAttemptResponse> result = aiResponseService.getAllResponsesFromAttemptsOfExercise("e1");

    // — then —
    // we get exactly the list the repo returned
    assertSame(publishedList, result);
    verify(attemptRepo).findByExerciseidContaining("e1");
    verify(aiResponseRepository).findByAttemptIdInAndPublished(List.of("x1"));
  }

  @Test
  @DisplayName("setPublished calls repository save and returns result")
  void setPublished_callsRepositorySaveAndReturnsResult() {
    // — given —
    AIAttemptResponse mockResp = mock(AIAttemptResponse.class);
    when(aiResponseRepository.findById("r2")).thenReturn(Optional.of(mockResp));
    when(aiResponseRepository.save(mockResp)).thenReturn(mockResp);

    // — when —
    AIAttemptResponse result = (AIAttemptResponse) aiResponseService.setPublished("r2", true);

    // — then —
    assertSame(mockResp, result);
    verify(aiResponseRepository).findById("r2");
    verify(aiResponseRepository).save(mockResp);
  }

  @Test
  @DisplayName("setPublished throws exception if response not found")
  void setPublished_throwsExceptionWhenNotFound() {
    when(aiResponseRepository.findById("x")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> aiResponseService.setPublished("x", true));
  }
}
