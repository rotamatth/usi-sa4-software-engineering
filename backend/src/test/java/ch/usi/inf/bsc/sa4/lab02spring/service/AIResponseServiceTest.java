package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.CheckedAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AIResponseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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

  @Mock private ExerciseRepository exerciseRepo;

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

  @Test
  @DisplayName("getAllResponsesFromAttemptsOfExercise returns published responses")
  void getAllResponsesFromAttemptsOfExercise_returnsPublishedResponses() {
    Attempt mockAttempt = mock(Attempt.class);
    when(mockAttempt.getAttemptid()).thenReturn("x1");
    when(attemptRepo.findByExerciseidContaining("e1")).thenReturn(List.of(mockAttempt));

    AIAttemptResponse mockResp = mock(AIAttemptResponse.class);
    List<AIAttemptResponse> publishedList = List.of(mockResp);
    when(aiResponseRepository.findByAttemptIdAndPublished(List.of("x1"))).thenReturn(publishedList);

    List<AIAttemptResponse> result =
        aiResponseService.getAllPublishedResponsesFromAttemptsOfExercise("e1");

    // we get exactly the list the repo returned
    assertSame(publishedList, result);
    verify(attemptRepo).findByExerciseidContaining("e1");
    verify(aiResponseRepository).findByAttemptIdAndPublished(List.of("x1"));
  }

  @Test
  @DisplayName("setPublished calls repository save and returns result")
  void setPublished_callsRepositorySaveAndReturnsResult() {

    AIAttemptResponse mockResp = mock(AIAttemptResponse.class);

    when(aiResponseRepository.findById("r2")).thenReturn(Optional.of(mockResp));
    when(aiResponseRepository.save(mockResp)).thenReturn(mockResp);
    AIAttemptResponse result = (AIAttemptResponse) aiResponseService.setPublished("r2", true);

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

  @Test
  @DisplayName("generateResponseForIncorrectAnswer returns empty when attempt not found")
  void generateResponseForIncorrectAnswer_attemptNotFound() {
    when(attemptRepo.findById("nonExistentId")).thenReturn(Optional.empty());

    Optional<AIAttemptResponse> result =
        aiResponseService.generateResponseForIncorrectAnswer("nonExistentId", 0);

    assertTrue(result.isEmpty());
    verify(attemptRepo).findById("nonExistentId");
  }

  @Test
  @DisplayName("generateResponseForIncorrectAnswer returns empty when exercise not found")
  void generateResponseForIncorrectAnswer_exerciseNotFound() {
    Attempt mockAttempt = mock(Attempt.class);
    when(mockAttempt.getExerciseid()).thenReturn("nonExistentExerciseId");
    when(attemptRepo.findById("attemptId")).thenReturn(Optional.of(mockAttempt));
    when(exerciseRepo.findById("nonExistentExerciseId")).thenReturn(Optional.empty());

    Optional<AIAttemptResponse> result =
        aiResponseService.generateResponseForIncorrectAnswer("attemptId", 0);

    assertTrue(result.isEmpty());
    verify(attemptRepo).findById("attemptId");
    verify(exerciseRepo).findById("nonExistentExerciseId");
  }

  @Test
  @DisplayName("generateResponseForIncorrectAnswer returns empty when answer index is invalid")
  void generateResponseForIncorrectAnswer_invalidAnswerIndex() {
    Attempt mockAttempt = mock(Attempt.class);
    Exercise mockExercise = mock(Exercise.class);
    List<CheckedAnswer> checkedAnswers = List.of(new CheckedAnswer(true, ""));
    List<Answer> answers = List.of(mock(Answer.class));

    when(mockAttempt.getExerciseid()).thenReturn("exerciseId");
    when(mockAttempt.getCheckedAnswers()).thenReturn(checkedAnswers);
    when(mockAttempt.getAnswers()).thenReturn(answers);
    when(attemptRepo.findById("attemptId")).thenReturn(Optional.of(mockAttempt));
    when(exerciseRepo.findById("exerciseId")).thenReturn(Optional.of(mockExercise));

    Optional<AIAttemptResponse> result =
        aiResponseService.generateResponseForIncorrectAnswer("attemptId", 0);

    assertTrue(result.isEmpty());
    verify(attemptRepo).findById("attemptId");
    verify(exerciseRepo).findById("exerciseId");
  }

  @Test
  @DisplayName("getAllResponsesFromAFile returns all responses for a file")
  void getAllResponsesFromAFile_returnsAllResponses() {
    // Given
    List<AIFileResponse> expectedResponses =
        List.of(
            new AIFileResponse("response1", "file123", "prompt1", "selected text1", "owner123"),
            new AIFileResponse("response2", "file123", "prompt2", "selected text2", "owner123"));
    when(aiResponseRepository.findByFileId("file123")).thenReturn(expectedResponses);

    // When
    List<AIFileResponse> result = aiResponseService.getAllResponsesFromAFile("file123");

    // Then
    assertEquals(expectedResponses, result);
    verify(aiResponseRepository).findByFileId("file123");
  }

  @Test
  @DisplayName("getPublishedResponsesForAnswer returns empty when attempt not found")
  void getPublishedResponsesForAnswer_returnsEmptyWhenAttemptNotFound() {
    // Given
    when(attemptRepo.findById("nonExistentAttempt")).thenReturn(Optional.empty());

    // When
    Optional<List<AIAttemptResponse>> result =
        aiResponseService.getPublishedResponsesForAnswer("nonExistentAttempt", 0);

    // Then
    assertTrue(result.isEmpty());
    verify(attemptRepo).findById("nonExistentAttempt");
  }

  @Test
  @DisplayName("getPublishedResponsesForAnswer returns empty when answer index is invalid")
  void getPublishedResponsesForAnswer_returnsEmptyWhenAnswerIndexInvalid() {
    // Given
    Attempt mockAttempt = mock(Attempt.class);
    when(mockAttempt.getAnswers()).thenReturn(List.of(mock(Answer.class)));
    when(attemptRepo.findById("attempt1")).thenReturn(Optional.of(mockAttempt));

    // When
    Optional<List<AIAttemptResponse>> result =
        aiResponseService.getPublishedResponsesForAnswer("attempt1", 1);

    // Then
    assertTrue(result.isEmpty());
    verify(attemptRepo).findById("attempt1");
  }

  @Test
  @DisplayName("getPublishedResponsesForAnswer returns matching published responses")
  void getPublishedResponsesForAnswer_returnsMatchingPublishedResponses() {
    // Given
    Attempt mockAttempt = mock(Attempt.class);
    Answer mockAnswer = mock(Answer.class);
    when(mockAnswer.value()).thenReturn("test answer");
    when(mockAttempt.getAnswers()).thenReturn(List.of(mockAnswer));
    when(mockAttempt.getExerciseid()).thenReturn("exercise1");
    when(mockAttempt.getVariantsAnswered()).thenReturn(List.of(0));
    when(attemptRepo.findById("attempt1")).thenReturn(Optional.of(mockAttempt));

    Attempt otherAttempt = mock(Attempt.class);
    when(otherAttempt.getAnswers()).thenReturn(List.of(mockAnswer));
    when(otherAttempt.getExerciseid()).thenReturn("exercise1");
    when(otherAttempt.getVariantsAnswered()).thenReturn(List.of(0));
    when(otherAttempt.getAttemptid()).thenReturn("attempt2");

    // Use ArrayList instead of List.of() to create a mutable list
    List<Attempt> attempts = new ArrayList<>();
    attempts.add(otherAttempt);
    when(attemptRepo.findByExerciseidContaining("exercise1")).thenReturn(attempts);

    AIAttemptResponse mockResponse = mock(AIAttemptResponse.class);
    when(mockResponse.isPublished()).thenReturn(true);
    when(mockResponse.getIndex()).thenReturn(0);
    when(otherAttempt.getAiResponses()).thenReturn(List.of(mockResponse));

    // When
    Optional<List<AIAttemptResponse>> result =
        aiResponseService.getPublishedResponsesForAnswer("attempt1", 0);

    // Then
    assertTrue(result.isPresent());
    List<AIAttemptResponse> responses = result.get();
    assertEquals(1, responses.size());
    assertSame(mockResponse, responses.get(0));
    verify(attemptRepo).findById("attempt1");
    verify(attemptRepo).findByExerciseidContaining("exercise1");
  }
}
